package com.version1.pat.customer.migration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.CustomerTest;
import com.version1.pat.customer.Project;
import com.version1.pat.customer.ProjectTest;

import java.util.*;
import java.util.stream.Collectors;

import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.migration.wave.MigrationWave;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecord;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import com.version1.pat.customer.portfolio.EntityType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;

@ExtendWith(MockitoExtension.class)
public class MigrationServiceTest {

  @Mock
  private MigrationRepository migrationRepository;
  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private MigrationToExcelService migrationToExcelService;

  @Mock
  private DocumentService documentService;

  private MigrationService migrationService;
  private Project mockProject = null;
  private Migration mockMigration = null;
  private List<Migration> mockMigrations = new ArrayList<>();
  private MigrationDto mockMigrationDto = new MigrationDto();
  private Customer mockCustomer;

  @BeforeEach
  public void setUp() {
    ModelMapper modelMapper = new ModelMapper();
    migrationService = new MigrationService(migrationRepository, modelMapper, customerRepository, migrationToExcelService, documentService);
    modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
    modelMapper.getConfiguration().setSkipNullEnabled(true);
    mockCustomer = CustomerTest.getMockCustomerFullyPopulated();
    mockProject = ProjectTest.getMockProject();
    mockProject.setCustomer(mockCustomer);
    mockMigration = MigrationTest.getMockMigration();
    mockMigrations.add(mockMigration);
    mockMigrationDto.setAtlasProjectCode("29767679");
    mockMigrationDto.setAtlasProjectName("AWS Cloud Migration");

    MigrationWave wave1 = setMigrationWave(1L, MigrationStatus.COMPLETE, mockMigration);
    MigrationWave wave2 = setMigrationWave(2L, MigrationStatus.IN_PROGRESS, mockMigration);
    MigrationWave wave3 = setMigrationWave(3L, MigrationStatus.MIGRATED, mockMigration);
    MigrationRecord record1 = setMigrationRecord(1L,EntityType.APPLICATION,MigrationStatus.COMPLETE,wave1);
    MigrationRecord record2 = setMigrationRecord(2L,EntityType.INFRASTRUCTURE,MigrationStatus.COMPLETE,wave2);
    MigrationRecord record3 = setMigrationRecord(3L,EntityType.COMPONENT,MigrationStatus.COMPLETE,wave3);
    MigrationRecord record4 = setMigrationRecord(4L,EntityType.APPLICATION,MigrationStatus.IN_PROGRESS,wave1);
    MigrationRecord record5 = setMigrationRecord(5L,EntityType.INFRASTRUCTURE,MigrationStatus.MIGRATED,wave2);
    MigrationRecord record6 = setMigrationRecord(6L,EntityType.COMPONENT,MigrationStatus.MIGRATED,wave3);

    wave1.setMigrationRecords(new HashSet<>(Arrays.asList(record1,record4)));
    wave2.setMigrationRecords(new HashSet<>(Arrays.asList(record2,record5)));
    wave3.setMigrationRecords(new HashSet<>(Arrays.asList(record3,record6)));
    mockMigration.setWaves(Arrays.asList(wave1,wave2,wave3));
  }

  @Test
  public void testGetMigrations() {
    when(migrationRepository.getMigrations(1L)).thenReturn(mockMigrations);

    List<Migration> actual = migrationService.getMigrations(1L);

    verify(migrationRepository, times(1)).getMigrations(1L);

    assertEquals(1, actual.size());
    assertEquals(89471285, actual.get(0).getProject().getAtlasProjectCode());
  }

  @Test
  public void testGetMigrationById() {

    when(migrationRepository.getMigrationById(1L, 1L)).thenReturn(mockMigration);

    Migration actual = migrationService.getMigrationById(1L, 1L);

    verify(migrationRepository, times(1)).getMigrationById(1L, 1L);

    assertEquals(89471285, actual.getProject().getAtlasProjectCode());
    assertEquals("AWS Migration Project", actual.getProject().getAtlasProjectName());
  }

  @Test
  public void testCreateMigration() {
    MigrationDto migrationDto = new MigrationDto();
    migrationDto.setAtlasProjectCode(mockProject.getAtlasProjectCode().toString());
    migrationDto.setAtlasProjectName(mockProject.getAtlasProjectName());
    when(customerRepository.findById(1L)).thenReturn(Optional.ofNullable(mockCustomer));
    Migration actual = migrationService.createMigration(migrationDto, 1L);
    verify(migrationRepository, times(1)).save(any());
    assertEquals(89471285, actual.getProject().getAtlasProjectCode());
    assertEquals(MigrationPlanningStatus.NO_PLAN, actual.getPlanningStatus());
  }

  @Test
  public void testUpdateMigration() {

    when(migrationRepository.getMigrationById(1L, 1L)).thenReturn(mockMigration);

    migrationService.updateMigration(mockMigrationDto, mockMigration.getId(), 1L);

    verify(migrationRepository, times(1)).getMigrationById(1L, 1L);
    verify(migrationRepository, times(1)).save(any());
  }

  @Test
  public void testDeleteMigration() {

    when(migrationRepository.getMigrationById(1L, 1L)).thenReturn(mockMigration);

    migrationService.deleteMigration(1L, mockMigration.getId());

    verify(migrationRepository, times(1)).getMigrationById(1L, 1L);
    verify(migrationRepository, times(1)).deleteById(1L);
  }

  @Test
  public void testGetMigrationSummaryForCustomer() {
    when(customerRepository.findById(1L)).thenReturn(Optional.ofNullable(mockCustomer));
    when(migrationRepository.getMigrations(1L)).thenReturn(mockMigrations);

    MigrationsSummaryDto dto = migrationService.getMigrationsSummaryForCustomer(1L);

    var waves = mockMigrations.stream().map(Migration::getWaves).flatMap(Collection::stream).collect(Collectors.toList());
    var records = waves.stream().map(MigrationWave::getMigrationRecords).flatMap(Collection::stream).collect(Collectors.toList());
    assertEquals(dto.getTotalProjects(), String.valueOf(mockCustomer.getProjects().size()));
    assertEquals(dto.getTotalWaves(), String.valueOf(mockMigration.getWaves().size()));
    assertEquals(dto.getCompletedWaves(), String.valueOf(waves.stream().filter(migrationWave -> migrationWave.getStatus().equals(MigrationStatus.COMPLETE))
            .collect(Collectors.toList()).size()));
    assertEquals(dto.getLinkedApplications(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.APPLICATION))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.getLinkedComponents(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.COMPONENT))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.getLinkedInfrastructures(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.INFRASTRUCTURE))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.getCompletedApplications(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.APPLICATION) && record.getStatus().equals(MigrationStatus.COMPLETE))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.getCompletedComponents(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.COMPONENT) && record.getStatus().equals(MigrationStatus.COMPLETE))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.getCompletedInfrastructures(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.INFRASTRUCTURE) && record.getStatus().equals(MigrationStatus.COMPLETE))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.getTotalApplications(), String.valueOf(mockCustomer.getApplications().size()));
    assertEquals(dto.getTotalComponents(), String.valueOf(mockCustomer.getComponents().size()));
    assertEquals(dto.getTotalInfrastructures(), String.valueOf(mockCustomer.getInfrastructures().size()));

  }

  @Test
  public void testGetMigrationWiseSummaryForCustomer() {
    when(customerRepository.findById(1L)).thenReturn(Optional.ofNullable(mockCustomer));
    when(migrationRepository.getMigrations(1L)).thenReturn(mockMigrations);

    List<MigrationWiseSummaryDto> dto = migrationService.getMigrationWiseSummaryForCustomer(1L);

    var waves = mockMigrations.stream().map(Migration::getWaves).flatMap(Collection::stream).collect(Collectors.toList());
    var records = waves.stream().map(MigrationWave::getMigrationRecords).flatMap(Collection::stream).collect(Collectors.toList());
    assertEquals(dto.size(), 1);
    assertEquals(dto.get(0).getProjectCode(), String.valueOf(mockProject.getAtlasProjectCode()));
    assertEquals(dto.get(0).getProjectName(), String.valueOf(mockProject.getAtlasProjectName()));
    assertEquals(dto.get(0).getProjectId(), String.valueOf(mockProject.getId()));
    assertEquals(dto.get(0).getMigrationType(), String.valueOf(mockMigration.getProject().getType()));
    assertEquals(dto.get(0).getTotalProjects(), String.valueOf(mockCustomer.getProjects().size()));
    assertEquals(dto.get(0).getTotalWaves(), String.valueOf(mockMigration.getWaves().size()));
    assertEquals(dto.get(0).getCompletedWaves(), String.valueOf(waves.stream().filter(migrationWave -> migrationWave.getStatus().equals(MigrationStatus.COMPLETE))
            .collect(Collectors.toList()).size()));
    assertEquals(dto.get(0).getLinkedApplications(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.APPLICATION))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.get(0).getLinkedComponents(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.COMPONENT))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.get(0).getLinkedInfrastructures(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.INFRASTRUCTURE))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.get(0).getCompletedApplications(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.APPLICATION) && record.getStatus().equals(MigrationStatus.COMPLETE))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.get(0).getCompletedComponents(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.COMPONENT) && record.getStatus().equals(MigrationStatus.COMPLETE))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.get(0).getCompletedInfrastructures(), String.valueOf((records.stream().filter(record -> record.getPortfolioEntityType().equals(EntityType.INFRASTRUCTURE) && record.getStatus().equals(MigrationStatus.COMPLETE))
            .collect(Collectors.toList())).size()));
    assertEquals(dto.get(0).getTotalApplications(), String.valueOf(mockCustomer.getApplications().size()));
    assertEquals(dto.get(0).getTotalComponents(), String.valueOf(mockCustomer.getComponents().size()));
    assertEquals(dto.get(0).getTotalInfrastructures(), String.valueOf(mockCustomer.getInfrastructures().size()));

  }

  public MigrationRecord setMigrationRecord(Long id, EntityType entity, MigrationStatus status, MigrationWave wave) {
    MigrationRecord migrationRecord = new MigrationRecord();
    migrationRecord.setPortfolioEntityType(entity);
    migrationRecord.setStatus(status);
    migrationRecord.setId(id);
    migrationRecord.setMigrationWave(wave);
    return migrationRecord;
  }

  public MigrationWave setMigrationWave(Long id, MigrationStatus status, Migration migration) {
    MigrationWave wave = new MigrationWave();
    wave.setMigration(migration);
    wave.setStatus(status);
    wave.setId(id);
    return wave;
  }
}
