package com.version1.pat.customer.migration;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.Project;
import com.version1.pat.customer.ProjectType;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.migration.wave.MigrationWave;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecord;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import com.version1.pat.customer.portfolio.EntityType;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class MigrationService {

  final MigrationRepository migrationRepository;
  final ModelMapper modelMapper;
  private CustomerRepository customerRepository;
  private List<Migration> migrationList = new ArrayList<>();
  private Migration migration;

  private MigrationToExcelService migrationToExcelService;

  private DocumentService documentService;

  @Autowired
  public MigrationService(MigrationRepository migrationRepository, ModelMapper modelMapper,
      CustomerRepository customerRepository, MigrationToExcelService migrationToExcelService, DocumentService documentService) {
    this.migrationRepository = migrationRepository;
    this.modelMapper = modelMapper;
    this.customerRepository = customerRepository;
    this.migrationToExcelService = migrationToExcelService;
    this.documentService = documentService;
  }

  public List<Migration> getMigrations(Long customerId) {
    log.info(
        "Inside getMigrations service method for fetching list of migrations present for customer with id "
            + customerId);
    Optional.ofNullable(migrationRepository.getMigrations(customerId))
        .ifPresentOrElse(migrations -> {
          migrationList = migrations;
        }, () -> {
          throw new ApiException("Migrations not present for customer with id " + customerId);
        });
    return migrationList;
  }

  public Migration getMigrationById(Long customerId, Long migrationId) {
    log.info(
        "Inside getMigrationById service method for fetching migration project details for migration with id "
            + migrationId + " and customer with id " + customerId);
    Optional.ofNullable(migrationRepository.getMigrationById(customerId, migrationId))
        .ifPresentOrElse(fetchedMigration -> {
          migration = fetchedMigration;
        }, () -> {
          throw new ApiException(
              "Migration with id " + migrationId + " not present for customer with id "
                  + customerId);
        });
    return migration;
  }

  public Migration createMigration(MigrationDto migrationDto, Long customerId) {
    log.info("Inside createMigration service method for creating new migration project with code "
        + migrationDto.getAtlasProjectCode() + " for customer with id " + customerId);
    Optional.ofNullable(customerRepository.findById(customerId)).ifPresentOrElse(customer -> {
      Project project = new Project();
      modelMapper.map(migrationDto, project);
      project.setCustomer(customer.get());
      project.setType(ProjectType.MIGRATION);
      migration = new Migration(project);
      migrationRepository.save(migration);
    }, () -> {
      throw new ApiException("Customer with " + customerId + " not present");
    });
    return migration;
  }

  public void updateMigration(MigrationDto migrationDto, Long migrationId, Long customerId) {
    log.info(
        "Inside updateMigration service method for updating migration project details for "
            + migrationId);
    Optional<Migration> optionalMigration = Optional.ofNullable(
        migrationRepository.getMigrationById(customerId, migrationId));
    optionalMigration.ifPresentOrElse(migration -> {
      Project project = migration.getProject();
      modelMapper.map(migrationDto, project);
      migration.setProject(project);
      migrationRepository.save(migration);
    }, () -> {
      throw new ApiException(
          "Specific migration " + migrationId + " not found for customer with id " + customerId);
    });
  }

  public void deleteMigration(Long customerId, Long migrationId) {
    log.info(
        "Inside deleteMigration service method for deleting migration project details for "
            + migrationId + " and for customer with id " + customerId);
    Optional.ofNullable(migrationRepository.getMigrationById(customerId, migrationId))
        .ifPresentOrElse(migration -> {
          migrationRepository.deleteById(migrationId);
        }, () -> {
          throw new ApiException(
              "Specific migration " + migrationId + " not found for customer with id "
                  + customerId);
        });
  }

  public SXSSFWorkbook downloadCustomerMigrationAsExcel(Long customerId, Long migrationId) throws Exception {
    log.info("entered into downloadCustomerMigrationAsExcel method for customer " + customerId + " for migration " + migrationId);
    return migrationToExcelService.writeMigrationRecordsToExcel(customerId);
  }

    public void uploadCustomerMigrationDocument(MultipartFile file, Long customerId, Long migrationId) throws IOException {
      log.info("entered into uploadCustomerMigrationDocument method for customer " + customerId + " for migration " + migrationId);
      documentService.uploadDocument(file, customerId, DocumentType.MIGRATION.getType(), Long.toString(migrationId));
      Optional.ofNullable(migrationRepository.findById(migrationId)).ifPresentOrElse(optionalMigration -> {
        optionalMigration.get().setPlanningStatus(MigrationPlanningStatus.PLAN_UPLOADED);
        migrationRepository.save(optionalMigration.get());
      }, () -> {
        throw new ApiException("Migration " + migrationId + " not present");
      });
    }

  public MigrationsSummaryDto getMigrationsSummaryForCustomer(Long customerId) {
    log.info("Inside getMigrationsSummaryForCustomer service method for fetching migration summary present for customer with id " + customerId);
    Optional<Customer> customer = customerRepository.findById(customerId);
    MigrationsSummaryDto dto = new MigrationsSummaryDto();
    customer.ifPresent(customer1 -> {
        Optional.ofNullable(migrationRepository.getMigrations(customerId))
                .ifPresentOrElse(migrations -> {
                    var waves = migrations.stream().map(Migration::getWaves)
                             .flatMap(Collection::stream).collect(Collectors.toList());
                    var records = waves.stream().map(MigrationWave::getMigrationRecords)
                             .flatMap(Collection::stream).collect(Collectors.toList());
                    getMigrationDetails(dto, migrations, waves, records, customer1);
                    }, () -> {
                      throw new ApiException("No migrations details present for customer with id " + customerId);
                });
      });
    return dto;
  }

    public void getMigrationDetails(MigrationsSummaryDto dto, List<Migration> migrations, List<MigrationWave> waves, List<MigrationRecord> records, Customer customer) {
        dto.setTotalProjects(String.valueOf((migrations.stream().map(Migration::getProject)
                .collect(Collectors.toList())).size()));
        dto.setTotalWaves(String.valueOf(migrations.stream().map(Migration::getWaves)
                .flatMap(Collection::stream).collect(Collectors.toList()).size()));
        dto.setCompletedWaves(String.valueOf(waves.stream().filter(migrationWave ->
                migrationWave.getStatus().equals(MigrationStatus.COMPLETE)).collect(Collectors.toList()).size()));
        dto.setLinkedApplications(String.valueOf((records.stream().filter(record ->
                record.getPortfolioEntityType().equals(EntityType.APPLICATION)).collect(Collectors.toList())).size()));
        dto.setLinkedComponents(String.valueOf((records.stream().filter(record ->
                record.getPortfolioEntityType().equals(EntityType.COMPONENT)).collect(Collectors.toList())).size()));
        dto.setLinkedInfrastructures(String.valueOf((records.stream().filter(record ->
                record.getPortfolioEntityType().equals(EntityType.INFRASTRUCTURE)).collect(Collectors.toList())).size()));
        dto.setCompletedApplications(String.valueOf((records.stream().filter(record ->
                        record.getPortfolioEntityType().equals(EntityType.APPLICATION) && record.getStatus().equals(MigrationStatus.COMPLETE))
                .collect(Collectors.toList())).size()));
        dto.setCompletedComponents(String.valueOf((records.stream().filter(record ->
                        record.getPortfolioEntityType().equals(EntityType.COMPONENT) && record.getStatus().equals(MigrationStatus.COMPLETE))
                .collect(Collectors.toList())).size()));
        dto.setCompletedInfrastructures(String.valueOf((records.stream().filter(record ->
                        record.getPortfolioEntityType().equals(EntityType.INFRASTRUCTURE) && record.getStatus().equals(MigrationStatus.COMPLETE))
                .collect(Collectors.toList())).size()));
        dto.setTotalApplications(String.valueOf(customer.getApplications().size()));
        dto.setTotalComponents(String.valueOf(customer.getComponents().size()));
        dto.setTotalInfrastructures(String.valueOf(customer.getInfrastructures().size()));
    }

    public List<MigrationWiseSummaryDto> getMigrationWiseSummaryForCustomer(Long customerId) {
        log.info("Inside getMigrationWiseSummaryForCustomer service method for fetching migration wise summary of each migrations present for customer with id " + customerId);
        Optional<Customer> customer = customerRepository.findById(customerId);
        List<MigrationWiseSummaryDto> dtos = new ArrayList<>();
        customer.ifPresent(customer1 -> {
            Optional.ofNullable(migrationRepository.getMigrations(customerId))
                    .ifPresentOrElse(migrations -> {
                        migrations.stream().forEach(mig -> {
                            MigrationWiseSummaryDto dto = new MigrationWiseSummaryDto();
                            var waves = mig.getWaves();
                            var records = waves.stream().map(MigrationWave::getMigrationRecords)
                                    .flatMap(Collection::stream).collect(Collectors.toList());
                            dto.setProjectCode(String.valueOf(mig.getProject().getAtlasProjectCode()));
                            dto.setProjectName(String.valueOf(mig.getProject().getAtlasProjectName()));
                            dto.setMigrationType(mig.getProject().getType().toString());
                            dto.setProjectId(String.valueOf(mig.getProject().getId()));
                            getMigrationDetails(dto, Arrays.asList(mig), waves, records, customer1);
                            dtos.add(dto);
                        });
                    }, () -> {
                        throw new ApiException("No detailed migrations wise summary present for customer with id " + customerId);
                    });
        });
        return dtos;
    }
}
