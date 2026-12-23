package com.version1.pat.customer.migration.wave.migrationrecord;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.migration.wave.MigrationWave;
import com.version1.pat.customer.migration.wave.MigrationWaveService;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentRepository;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MigrationRecordService {

  private MigrationRecordRepository migrationRecordRepository;
  private MigrationWaveService migrationWaveService;
  private ModelMapper modelMapper;
  private InfrastructureRepository infrastructureRepository;
  private ApplicationRepository applicationRepository;
  private ComponentRepository componentRepository;
  private List<Infrastructure> infrastructureList = new ArrayList<>();
  private List<Application> applicationList = new ArrayList<>();
  private List<Component> componentList = new ArrayList<>();
  @Value("${migration.blocked.threshold}")
  private Integer MIGRATION_BLOCKED_THRESHOLD;

  @Autowired
  public MigrationRecordService(MigrationRecordRepository migrationRecordRepository,
      MigrationWaveService migrationWaveService,
      ModelMapper modelMapper,
      InfrastructureRepository infrastructureRepository,
      ApplicationRepository applicationRepository, ComponentRepository componentRepository) {
    this.migrationRecordRepository = migrationRecordRepository;
    this.migrationWaveService = migrationWaveService;
    this.modelMapper = modelMapper;
    this.infrastructureRepository = infrastructureRepository;
    this.componentRepository = componentRepository;
    this.applicationRepository = applicationRepository;
  }

  public List<MigrationRecordDetail> getMigrationRecords(Long customerId, Long migrationId,
      Long waveId) {
    log.info(
        "Inside getMigrationRecords service method for fetching list of migration records present for wave with id "
            + waveId +
            " and migration project with id " + migrationId);
    List<MigrationRecordDetail> migrationRecordsDetails = new ArrayList<>();
    Optional.ofNullable(infrastructureRepository.getLinkedInfrastructuresForMigration(customerId))
        .ifPresentOrElse(infrastructures ->
                infrastructureList = infrastructures
            , () -> {
              throw new ApiException(
                  "Infrastructures are not present for customer with id " + customerId);
            });
    Optional.ofNullable(applicationRepository.getLinkedApplicationsForMigration(customerId))
        .ifPresentOrElse(applications ->
                applicationList = applications
            , () -> {
              throw new ApiException(
                  "Applications are not present for customer with id " + customerId);
            });
    Optional.ofNullable(componentRepository.getLinkedComponentsForMigration(customerId))
        .ifPresentOrElse(components ->
                componentList = components
            , () -> {
              throw new ApiException(
                  "Components are not present for customer with id " + customerId);
            });
    Optional.ofNullable(
            migrationRecordRepository.getMigrationRecords(customerId, migrationId, waveId))
        .ifPresentOrElse(migrationRecords -> {
          migrationRecords.stream()
              .filter(migrationRecord -> migrationRecord.getPortfolioEntityType()
                  .equals(EntityType.INFRASTRUCTURE))
              .forEach(migrationRecord -> {
                Optional.ofNullable(
                        infrastructureList.stream().filter(
                            infrastructure -> migrationRecord.getPortfolioEntityId()
                                .equals(infrastructure.getId())
                        ).findFirst())
                    .ifPresentOrElse(infrastructure -> {
                      if (!infrastructure.isEmpty()) {
                        MigrationRecordDetail migrationRecordDetail = new MigrationRecordDetail();
                        migrationRecordDetail.setName(infrastructure.get().getName());
                        migrationRecordDetail.setEnvironment(infrastructure.get().getEnvironment());
                        migrationRecordDetail.setPortfolioEntityType(
                            EntityType.INFRASTRUCTURE.toString());
                        migrationRecordDetail.setStatus(migrationRecord.getStatus().toString());
                        migrationRecordDetail.setId(migrationRecord.getId());
                        migrationRecordDetail.setPortfolioEntityId(
                            migrationRecord.getPortfolioEntityId());
                        migrationRecordsDetails.add(migrationRecordDetail);
                      }
                    }, () -> {
                      throw new ApiException(
                          "Infrastructure with id " + migrationRecord.getPortfolioEntityId()
                              + " not found");
                    });
              });
          migrationRecords.stream()
              .filter(migrationRecord -> migrationRecord.getPortfolioEntityType()
                  .equals(EntityType.APPLICATION))
              .forEach(migrationRecord -> {
                Optional.ofNullable(
                        applicationList.stream().filter(
                            application -> migrationRecord.getPortfolioEntityId().equals(
                                application.getId())).findFirst())
                    .ifPresentOrElse(application -> {
                      if (!application.isEmpty()) {
                        MigrationRecordDetail migrationRecordDetail = new MigrationRecordDetail();
                        migrationRecordDetail.setName(application.get().getName());
                        migrationRecordDetail.setEnvironment(application.get().getEnvironment());
                        migrationRecordDetail.setPortfolioEntityType(
                            EntityType.APPLICATION.toString());
                        migrationRecordDetail.setStatus(migrationRecord.getStatus().toString());
                        migrationRecordDetail.setId(migrationRecord.getId());
                        migrationRecordDetail.setPortfolioEntityId(
                            migrationRecord.getPortfolioEntityId());
                        migrationRecordsDetails.add(migrationRecordDetail);
                      }
                    }, () -> {
                      throw new ApiException(
                          "Application with id " + migrationRecord.getPortfolioEntityId()
                              + " not found");
                    });
              });
          migrationRecords.stream()
              .filter(migrationRecord -> migrationRecord.getPortfolioEntityType()
                  .equals(EntityType.COMPONENT))
              .forEach(migrationRecord -> {
                Optional.ofNullable(
                        componentList.stream().filter(
                            component -> migrationRecord.getPortfolioEntityId().equals(
                                component.getId())).findFirst())
                    .ifPresentOrElse(component -> {
                      if (!component.isEmpty()) {
                        MigrationRecordDetail migrationRecordDetail = new MigrationRecordDetail();
                        migrationRecordDetail.setName(component.get().getComponentName());
                        migrationRecordDetail.setEnvironment(component.get().getEnvironment());
                        migrationRecordDetail.setPortfolioEntityType(
                            EntityType.COMPONENT.toString());
                        migrationRecordDetail.setStatus(migrationRecord.getStatus().toString());
                        migrationRecordDetail.setId(migrationRecord.getId());
                        migrationRecordDetail.setPortfolioEntityId(
                            migrationRecord.getPortfolioEntityId());
                        migrationRecordsDetails.add(migrationRecordDetail);
                      }
                    }, () -> {
                      throw new ApiException(
                          "Component with id " + migrationRecord.getPortfolioEntityId()
                              + " not found");
                    });
              });
        }, () -> {
          throw new ApiException("No migration records present for wave with id " + waveId
              + " and migration project with id " + migrationId);
        });
    return migrationRecordsDetails;
  }

  public MigrationRecord getMigrationRecordById(Long migrationRecordId) {
    log.info(
        "Inside getMigrationRecordById service method for fetching migration record details "
            + migrationRecordId);
    return migrationRecordRepository.findById(migrationRecordId).get();
  }

  public List<MigrationRecord> createMigrationRecords(
      List<MigrationRecordDto> migrationRecordDtoList, Long waveId, Long migrationId,
      Long customerId) {
    log.info(
        "Inside createMigrationRecord service method for creating migration records");
    List<MigrationRecord> createdMigrationRecords = new ArrayList<>();

    Optional.ofNullable(migrationWaveService.getMigrationWaveById(customerId, migrationId, waveId))
        .ifPresentOrElse(wave -> {
          migrationRecordDtoList.stream().forEach(migrationRecordDto -> {
            MigrationRecord migrationRecord = new MigrationRecord();
            modelMapper.map(migrationRecordDto, migrationRecord);
            migrationRecord.setMigrationWave(wave);
            migrationRecord.setStatus(MigrationStatus.NOT_STARTED);
            migrationRecordRepository.save(migrationRecord);
            createdMigrationRecords.add(migrationRecord);
          });
          Optional.ofNullable(
                  migrationRecordRepository.getMigrationRecords(customerId, migrationId, waveId))
              .ifPresentOrElse(migrationRecords -> {
                updateMigrationWaveStatus(migrationRecords, customerId, migrationId, waveId);
              }, () -> {
                throw new ApiException("Migration records not present for wave with id " + waveId
                    + " for customer with id " + customerId + " and for migration with id "
                    + migrationId);
              });
        }, () -> {
          throw new ApiException(
              "Specific migration wave " + waveId + " not found for migration with id "
                  + migrationId + " and for customer with id " + customerId);
        });
    return createdMigrationRecords;
  }

  public void updateMigrationRecords(List<MigrationRecordDto> migrationRecordsDtoListToUpdate,
      Long customerId,
      Long migrationId, Long waveId) {
    log.info(
        "Inside updateMigrationRecord service method for updating migration record details for customer with id "
            + customerId + " and migration with id " + migrationId);
    List<MigrationRecord> updatedMigrationRecords = new ArrayList<>();
    Long newWaveId = null;
    if (migrationRecordsDtoListToUpdate.stream()
        .anyMatch(migrationRecordDto -> migrationRecordDto.getNewWaveId() != null)) {
      newWaveId = Long.valueOf(migrationRecordsDtoListToUpdate.get(0).getNewWaveId());
      Optional.ofNullable(
              migrationWaveService.getMigrationWaveById(customerId, migrationId, newWaveId))
          .ifPresentOrElse(migrationWave -> {
            migrationRecordsDtoListToUpdate.stream().forEach(migrationRecordDto -> {
              MigrationRecord migrationRecord = new MigrationRecord();
              modelMapper.map(migrationRecordDto, migrationRecord);
              migrationRecord.setMigrationWave(migrationWave);
              updatedMigrationRecords.add(migrationRecord);
            });
          }, () -> {
            throw new ApiException("Migration wave with id " + Long.valueOf(
                migrationRecordsDtoListToUpdate.get(0).getNewWaveId())
                + " is not present for customer with id " + customerId
                + " and migration with id " + migrationId);
          });
    } else {
      Optional.ofNullable(
              migrationWaveService.getMigrationWaveById(customerId, migrationId, waveId))
          .ifPresentOrElse(migrationWave -> {
            migrationRecordsDtoListToUpdate.stream().forEach(migrationRecordDto -> {
              MigrationRecord migrationRecord = new MigrationRecord();
              modelMapper.map(migrationRecordDto, migrationRecord);
              migrationRecord.setMigrationWave(migrationWave);
              updatedMigrationRecords.add(migrationRecord);
            });
          }, () -> {
            throw new ApiException(
                "Migration wave with id " + waveId + " is not present for customer with id "
                    + customerId + " and migration with id " + migrationId);
          });
    }
    migrationRecordRepository.saveAll(updatedMigrationRecords);
    if (newWaveId != null) {
      Optional.ofNullable(
              migrationRecordRepository.getMigrationRecords(customerId, migrationId, newWaveId))
          .ifPresentOrElse(migrationRecords -> {
            updateMigrationWaveStatus(migrationRecords, customerId, migrationId,
                migrationRecords.get(0).getMigrationWave().getId());
          }, () -> {
            throw new ApiException("Migration records not present for wave with id " + waveId
                + " for customer with id " + customerId + " and for migration with id "
                + migrationId);
          });
    }
    Optional.ofNullable(
            migrationRecordRepository.getMigrationRecords(customerId, migrationId, waveId))
        .ifPresentOrElse(migrationRecords -> {
          updateMigrationWaveStatus(migrationRecords, customerId, migrationId, waveId);
        }, () -> {
          throw new ApiException("Migration records not present for wave with id " + waveId
              + " for customer with id " + customerId + " and for migration with id "
              + migrationId);
        });
  }

  public void deleteMigrationRecords(List<MigrationRecord> migrationRecordsToDelete,
      Long customerId,
      Long migrationId, Long waveId) {
    log.info(
        "Inside deleteMigrationRecords service method for deleting migration record details for selected entities for customer "
            + customerId + " ,migration " + migrationId + " and wave " + waveId);
    Optional.ofNullable(migrationWaveService.getMigrationWaves(migrationId, customerId))
        .ifPresentOrElse(migrationWaves -> {
          MigrationWave migrationWave = migrationWaves.stream()
              .filter(x -> x.getId().equals(waveId))
              .findFirst()
              .orElse(null);
          Optional.ofNullable(migrationWave).ifPresentOrElse(wave -> {
            List<Long> recordIdsToDelete = migrationRecordsToDelete.stream()
                .map(migrationRecord -> migrationRecord.getId()).collect(
                    Collectors.toList());
            migrationRecordRepository.deleteAllById(recordIdsToDelete);
            Optional.ofNullable(
                    migrationRecordRepository.getMigrationRecords(customerId, migrationId, waveId))
                .ifPresentOrElse(migrationRecords -> {
                  updateMigrationWaveStatus(migrationRecords, customerId, migrationId, waveId);
                }, () -> {
                  throw new ApiException("Migration records not present for wave with id " + waveId
                      + " for customer with id " + customerId + " and for migration with id "
                      + migrationId);
                });
          }, () -> {
            throw new ApiException(
                "Specific migration wave " + waveId + " not found for migration with id "
                    + migrationId + " and for customer with id " + customerId);
          });
        }, () -> {
          throw new ApiException(
              "Specific migration " + migrationId + " not found for customer with id "
                  + customerId);
        });
  }

  private int calculateBlockagePercent(int total, int blocked) {
    return (blocked * 100) / total;
  }

  private void updateMigrationWaveStatus(List<MigrationRecord> migrationRecords, Long customerId,
      Long migrationId, Long waveId) {
    log.info(
        "Inside updateMigrationWaveStatus method for updating status of migration wave with id "
            + waveId + " for migration project "
            + migrationId + " and customer with id " + customerId);
    if (migrationRecords.stream().allMatch(
        migrationRecord -> migrationRecord.getStatus().equals(MigrationStatus.DESCOPED))) {
      migrationWaveService.updateMigrationWaveStatus(customerId, migrationId, waveId,
          MigrationStatus.DESCOPED);
      return;
    }
    for (MigrationStatus status : MigrationStatus.values()) {
      if (migrationRecords.stream().allMatch(
          migrationRecord -> migrationRecord.getStatus().equals(MigrationStatus.DESCOPED)
              || migrationRecord.getStatus().equals(status))) {
        migrationWaveService.updateMigrationWaveStatus(customerId, migrationId, waveId,
            status);
        return;
      }
    }
    if (migrationRecords.stream()
        .anyMatch(migrationRecord -> migrationRecord.getStatus().equals(MigrationStatus.BLOCKED))) {
      int blockedCount = countOfStatus(migrationRecords, MigrationStatus.BLOCKED);
      int descopedCount = countOfStatus(migrationRecords, MigrationStatus.DESCOPED);
      int totalCount = migrationRecords.size() - descopedCount;
      if (calculateBlockagePercent(totalCount, blockedCount) >= MIGRATION_BLOCKED_THRESHOLD) {
        migrationWaveService.updateMigrationWaveStatus(customerId, migrationId, waveId,
            MigrationStatus.BLOCKED);
      } else {
        migrationWaveService.updateMigrationWaveStatus(customerId, migrationId, waveId,
            MigrationStatus.IN_PROGRESS);
      }
    } else {
      migrationWaveService.updateMigrationWaveStatus(customerId, migrationId, waveId,
          MigrationStatus.IN_PROGRESS);
    }
  }

  private int countOfStatus(List<MigrationRecord> migrationRecords, MigrationStatus status) {
    return migrationRecords.stream()
        .filter(migrationRecord -> migrationRecord.getStatus() != null && migrationRecord.getStatus().equals(status)).collect(
            Collectors.toList()).size();
  }

  public List<MigrationStatus> getAssociatedMigrationStatusList(List<Long> idList, String entityType) {
      log.info("Inside getAssociatedMigrationStatusList service method for fetching list of all associated migration status associated with respective entities");
      return migrationRecordRepository.getMigrationStatus(idList, entityType);
  }

  public MigrationStatus getEffectiveMigrationStatus(List<MigrationStatus> migrationStatuses) {
      log.info("Inside GetEffectiveMigrationStatus service method for fetching list of all associated migration status associated to a specific sub capability");
      MigrationStatus migrationStatus = null;
      if (Optional.ofNullable(migrationStatuses).filter(statuses -> !statuses.isEmpty()).isPresent()) {
          if (migrationStatuses.stream().filter(Objects::nonNull).allMatch(
                  status -> status.equals(MigrationStatus.DESCOPED))) {
              return MigrationStatus.DESCOPED;
          }
          for (MigrationStatus status : MigrationStatus.values()) {
              if (migrationStatuses.stream().filter(Objects::nonNull).allMatch(
                      stat -> stat.equals(MigrationStatus.DESCOPED)
                              || stat.equals(status))) {
                  return status;
              }
          }
          if (migrationStatuses.stream().filter(Objects::nonNull)
                  .anyMatch(status -> status.equals(MigrationStatus.BLOCKED))) {
              int blockedCount = migrationStatuses.stream().filter(status -> status.equals(MigrationStatus.BLOCKED)).collect(Collectors.toList()).size();
              int descopedCount = migrationStatuses.stream().filter(status -> status.equals(MigrationStatus.DESCOPED)).collect(Collectors.toList()).size();
              int totalCount = migrationStatuses.size() - descopedCount;
              if (calculateBlockagePercent(totalCount, blockedCount) >= MIGRATION_BLOCKED_THRESHOLD) {
                  migrationStatus = MigrationStatus.BLOCKED;
              } else {
                  migrationStatus = MigrationStatus.IN_PROGRESS;
              }
          } else {
              migrationStatus = MigrationStatus.IN_PROGRESS;
          }
      }
      return migrationStatus;
  }
}
