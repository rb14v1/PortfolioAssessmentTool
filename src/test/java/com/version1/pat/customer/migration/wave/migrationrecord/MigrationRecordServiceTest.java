package com.version1.pat.customer.migration.wave.migrationrecord;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.migration.*;
import com.version1.pat.customer.migration.wave.MigrationWave;
import com.version1.pat.customer.migration.wave.MigrationWaveRepository;
import com.version1.pat.customer.migration.wave.MigrationWaveService;
import com.version1.pat.customer.migration.wave.MigrationWaveTest;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentRepository;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
public class MigrationRecordServiceTest {

  @Mock
  private MigrationRecordRepository migrationRecordRepository;
  @Mock
  private MigrationWaveRepository migrationWaveRepository;
  @Mock
  private MigrationRepository migrationRepository;
  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private MigrationToExcelService migrationToExcelService;
  private MigrationService migrationService;
  private MigrationRecordService migrationRecordService;
  private MigrationWaveService migrationWaveService;
  private MigrationWave mockMigrationWave;
  private MigrationRecord mockMigrationRecord;
  private MigrationRecordDto mockMigrationRecordDto;
  private Migration mockMigration;
  private ModelMapper modelMapper;
  private List<MigrationRecord> mockMigrationRecords = new ArrayList<>();
  private List<MigrationWave> mockMigrationWaves = new ArrayList<>();
  private List<MigrationRecordDto> mockMigrationRecordDtoList = new ArrayList<>();
  private Infrastructure mockInfra1 = new Infrastructure();
  private Application mockApp2 = new Application();
  private Component mockComp1 = new Component();
  @Mock
  private ApplicationRepository applicationRepository;
  @Mock
  private InfrastructureRepository infrastructureRepository;
  @Mock
  private ComponentRepository componentRepository;

  @Mock
  private DocumentService documentService;

  private List<Application> mockApps = new ArrayList<>();
  List<MigrationRecordDto> migrationRecordDtoListToUpdateStatus = new ArrayList<>();

  @BeforeEach
  public void setUp() {
    modelMapper = new ModelMapper();
    migrationService = new MigrationService(migrationRepository, modelMapper, customerRepository, migrationToExcelService, documentService);
    migrationWaveService = new MigrationWaveService(migrationService, migrationWaveRepository,
        modelMapper);
    migrationRecordService = new MigrationRecordService(migrationRecordRepository,
        migrationWaveService, modelMapper, infrastructureRepository, applicationRepository,
        componentRepository);
    modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
    modelMapper.getConfiguration().setSkipNullEnabled(true);
    mockMigration = MigrationTest.getMockMigration();
    mockMigrationWave = MigrationWaveTest.getMockMigrationWave();
    mockMigration.setWaves(Arrays.asList(mockMigrationWave));
    mockMigrationRecord = MigrationRecordTest.getMockMigrationRecord();
    MigrationRecord mockMigrationRecord1 = MigrationRecordTest.getMockMigrationRecord();
    mockMigrationRecord1.setId(2l);
    mockMigrationRecord1.setStatus(MigrationStatus.IN_PROGRESS);
    MigrationRecord mockMigrationRecord2 = MigrationRecordTest.getMockMigrationRecord();
    mockMigrationRecord2.setId(3l);
    mockMigrationRecord2.setStatus(MigrationStatus.MIGRATED);
    MigrationRecord mockMigrationRecord3 = MigrationRecordTest.getMockMigrationRecord();
    mockMigrationRecord3.setId(4l);
    mockMigrationRecord3.setStatus(MigrationStatus.COMPLETE);
    MigrationRecord mockMigrationRecord4 = MigrationRecordTest.getMockMigrationRecord();
    mockMigrationRecord4.setId(5l);
    mockMigrationRecord4.setStatus(MigrationStatus.BLOCKED);
    mockMigrationRecordDto = new MigrationRecordDto();
    mockMigrationRecordDto.setPortfolioEntityId(
        mockMigrationRecord.getPortfolioEntityId().toString());
    mockMigrationRecordDto.setPortfolioEntityType(
        mockMigrationRecord.getPortfolioEntityType().toString());
    mockMigrationRecordDtoList.add(mockMigrationRecordDto);
    mockMigrationRecords.add(mockMigrationRecord);
    mockMigrationRecords.add(mockMigrationRecord1);
    mockMigrationRecords.add(mockMigrationRecord2);
    mockMigrationRecords.add(mockMigrationRecord3);
    mockMigrationRecords.add(mockMigrationRecord4);
    MigrationRecordDto recordDto1 = new MigrationRecordDto();
    recordDto1.setId("1");
    recordDto1.setStatus(MigrationStatus.NOT_STARTED.toString());
    recordDto1.setPortfolioEntityId(
        mockMigrationRecord.getPortfolioEntityId().toString());
    recordDto1.setPortfolioEntityType(
        mockMigrationRecord.getPortfolioEntityType().toString());
    migrationRecordDtoListToUpdateStatus.add(recordDto1);
    MigrationRecordDto recordDto2 = new MigrationRecordDto();
    recordDto2.setId("2");
    recordDto2.setStatus(MigrationStatus.MIGRATED.toString());
    recordDto2.setPortfolioEntityId(
        mockMigrationRecord.getPortfolioEntityId().toString());
    recordDto1.setPortfolioEntityType(
        mockMigrationRecord.getPortfolioEntityType().toString());
    migrationRecordDtoListToUpdateStatus.add(recordDto2);
    MigrationRecordDto recordDto3 = new MigrationRecordDto();
    recordDto3.setId("3");
    recordDto3.setStatus(MigrationStatus.IN_PROGRESS.toString());
    recordDto3.setPortfolioEntityId(
        mockMigrationRecord.getPortfolioEntityId().toString());
    recordDto1.setPortfolioEntityType(
        mockMigrationRecord.getPortfolioEntityType().toString());
    migrationRecordDtoListToUpdateStatus.add(recordDto3);
    Set<MigrationRecord> migrationRecordsSet = new HashSet<>();
    migrationRecordsSet.add(mockMigrationRecord);
    migrationRecordsSet.add(mockMigrationRecord1);
    migrationRecordsSet.add(mockMigrationRecord2);
    migrationRecordsSet.add(mockMigrationRecord3);
    migrationRecordsSet.add(mockMigrationRecord4);
    mockMigrationWave.setMigrationRecords(migrationRecordsSet);
    mockInfra1.setId(2L);
    mockInfra1.setInScope(true);
    mockInfra1.setInfrastructureType("Infra One");
    mockApp2.setId(2L);
    mockApp2.setName("App Two");
    mockApps.add(mockApp2);
    mockComp1.setId(1L);
    mockComp1.setComponentName("Comp One");
    mockMigrationWaves.add(mockMigrationWave);
    ReflectionTestUtils.setField(migrationRecordService, "MIGRATION_BLOCKED_THRESHOLD", 20);
  }

  @Test
  public void testGetMigrationRecords() {
    when(migrationRecordRepository.getMigrationRecords(1L, 1L, 1L)).thenReturn(
        mockMigrationRecords);
    when(applicationRepository.getLinkedApplicationsForMigration(1L)).thenReturn(
        mockApps);

    List<MigrationRecordDetail> actual = migrationRecordService.getMigrationRecords(1L, 1L, 1L);

    verify(migrationRecordRepository, times(1)).getMigrationRecords(1L, 1L, 1L);

    assertEquals(5, actual.size());
    assertEquals(EntityType.APPLICATION.toString(), actual.get(0).getPortfolioEntityType());
  }

  @Test
  public void testGetMigrationRecordById() {

    when(migrationRecordRepository.findById(1L)).thenReturn(Optional.of(mockMigrationRecord));

    MigrationRecord actual = migrationRecordService.getMigrationRecordById(1L);

    verify(migrationRecordRepository, times(1)).findById(1L);

    assertEquals(2L, actual.getPortfolioEntityId());
    assertEquals(EntityType.APPLICATION, actual.getPortfolioEntityType());
  }

  @Test
  public void testCreateMigrationRecords() {
    when(migrationWaveRepository.getMigrationWaveById(1l, 1l, 1l)).thenReturn(mockMigrationWave);
    when(migrationRecordRepository.getMigrationRecords(1L, 1L, 1L)).thenReturn(
        mockMigrationRecords);
    List<MigrationRecord> actualList = migrationRecordService.createMigrationRecords(
        mockMigrationRecordDtoList,
        mockMigrationWave.getId(), mockMigrationWave.getMigration().getId(), 1L);
    verify(migrationRecordRepository, times(1)).save(any());
    assertEquals(2L, actualList.get(0).getPortfolioEntityId());
    assertEquals(MigrationStatus.BLOCKED, mockMigrationWave.getStatus());
  }

  @Test
  public void testUpdateMigrationRecords() {
    when(migrationWaveRepository.getMigrationWaveById(1l, 1l, 1l)).thenReturn(mockMigrationWave);
    when(migrationRecordRepository.getMigrationRecords(1L, 1L, 1L)).thenReturn(
        mockMigrationRecords);
    migrationRecordService.updateMigrationRecords(migrationRecordDtoListToUpdateStatus, 1L,
        mockMigration.getId(),
        mockMigrationWave.getId());
    verify(migrationRecordRepository, times(1)).saveAll(any());
    assertEquals(MigrationStatus.BLOCKED, mockMigrationWave.getStatus());
  }

  @Test
  public void testMigrationWaveStatus() {
    assert_MigrationWaveStatus(MigrationStatus.IN_PROGRESS, MigrationStatus.IN_PROGRESS,
        MigrationStatus.COMPLETE, MigrationStatus.MIGRATED, MigrationStatus.DESCOPED,
        MigrationStatus.NOT_STARTED);
    assert_MigrationWaveStatus(MigrationStatus.BLOCKED, MigrationStatus.IN_PROGRESS,
        MigrationStatus.COMPLETE, MigrationStatus.MIGRATED, MigrationStatus.DESCOPED,
        MigrationStatus.BLOCKED);
    assert_MigrationWaveStatus(MigrationStatus.BLOCKED, MigrationStatus.IN_PROGRESS,
        MigrationStatus.COMPLETE, MigrationStatus.MIGRATED, MigrationStatus.BLOCKED,
        MigrationStatus.NOT_STARTED);
    assert_MigrationWaveStatus(MigrationStatus.NOT_STARTED, MigrationStatus.NOT_STARTED,
        MigrationStatus.NOT_STARTED, MigrationStatus.DESCOPED, MigrationStatus.DESCOPED,
        MigrationStatus.NOT_STARTED);
    assert_MigrationWaveStatus(MigrationStatus.MIGRATED, MigrationStatus.MIGRATED,
        MigrationStatus.MIGRATED, MigrationStatus.DESCOPED, MigrationStatus.DESCOPED,
        MigrationStatus.MIGRATED);
    assert_MigrationWaveStatus(MigrationStatus.COMPLETE, MigrationStatus.COMPLETE,
        MigrationStatus.COMPLETE, MigrationStatus.DESCOPED, MigrationStatus.DESCOPED,
        MigrationStatus.COMPLETE);
    assert_MigrationWaveStatus(MigrationStatus.DESCOPED, MigrationStatus.DESCOPED,
        MigrationStatus.DESCOPED, MigrationStatus.DESCOPED, MigrationStatus.DESCOPED,
        MigrationStatus.DESCOPED);
  }

  private void assert_MigrationWaveStatus(MigrationStatus expected, MigrationStatus... statusVals) {
    when(migrationWaveRepository.getMigrationWaveById(1l, 1l, 1l)).thenReturn(mockMigrationWave);
    for (int i = 0; i < statusVals.length; i++) {
      mockMigrationRecords.get(i).setStatus(statusVals[i]);
    }
    when(migrationRecordRepository.getMigrationRecords(1L, 1L, 1L)).thenReturn(
        mockMigrationRecords);
    migrationRecordService.updateMigrationRecords(migrationRecordDtoListToUpdateStatus, 1L,
        mockMigration.getId(),
        mockMigrationWave.getId());
    assertEquals(expected, mockMigrationWave.getStatus());
  }

  @Test
  public void testEnumFieldMapping() {
    mockMigrationRecordDto.setStatus(MigrationStatus.MIGRATED.toString());
    modelMapper.map(mockMigrationRecordDto, mockMigrationRecord);
    assertEquals(MigrationStatus.MIGRATED, mockMigrationRecord.getStatus());
  }

  @Test
  public void testDeleteMigrationRecords() {
    when(migrationWaveService.getMigrationWaves(1l, 1L)).thenReturn(mockMigrationWaves);
    when(migrationWaveRepository.getMigrationWaveById(1l, 1l, 1l)).thenReturn(mockMigrationWave);
    List<MigrationRecord> migrationRecordsToDelete = mockMigrationRecords.stream()
        .filter(migrationRecord -> migrationRecord.getStatus().equals(MigrationStatus.BLOCKED))
        .collect(
            Collectors.toList());
    List<Long> recordIdsToDelete = migrationRecordsToDelete.stream()
        .map(migrationRecord -> migrationRecord.getId()).collect(Collectors.toList());
    List<MigrationRecord> latestMigrationRecords = mockMigrationRecords.stream()
        .filter(migrationRecord -> !migrationRecord.getStatus().equals(MigrationStatus.BLOCKED))
        .collect(
            Collectors.toList());
    when(migrationRecordRepository.getMigrationRecords(1L, 1L, 1L)).thenReturn(
        latestMigrationRecords);
    migrationRecordService.deleteMigrationRecords(migrationRecordsToDelete, 1L, 1L, 1L);
    verify(migrationRecordRepository, times(1)).deleteAllById(eq(recordIdsToDelete));
    assertEquals(MigrationStatus.IN_PROGRESS, mockMigrationWave.getStatus());
  }

  @Test
  public void testGetEffectiveMigrationStatus() {
    assert_GetEffectiveMigrationStatus(MigrationStatus.IN_PROGRESS, MigrationStatus.IN_PROGRESS,
            MigrationStatus.COMPLETE, MigrationStatus.MIGRATED, MigrationStatus.DESCOPED,
            MigrationStatus.NOT_STARTED);
    assert_GetEffectiveMigrationStatus(MigrationStatus.BLOCKED, MigrationStatus.IN_PROGRESS,
            MigrationStatus.COMPLETE, MigrationStatus.MIGRATED, MigrationStatus.DESCOPED,
            MigrationStatus.BLOCKED);
    assert_GetEffectiveMigrationStatus(MigrationStatus.BLOCKED, MigrationStatus.IN_PROGRESS,
            MigrationStatus.COMPLETE, MigrationStatus.MIGRATED, MigrationStatus.BLOCKED,
            MigrationStatus.NOT_STARTED);
    assert_GetEffectiveMigrationStatus(MigrationStatus.NOT_STARTED, MigrationStatus.NOT_STARTED,
            MigrationStatus.NOT_STARTED, MigrationStatus.DESCOPED, MigrationStatus.DESCOPED,
            MigrationStatus.NOT_STARTED);
    assert_GetEffectiveMigrationStatus(MigrationStatus.MIGRATED, MigrationStatus.MIGRATED,
            MigrationStatus.MIGRATED, MigrationStatus.DESCOPED, MigrationStatus.DESCOPED,
            MigrationStatus.MIGRATED);
    assert_GetEffectiveMigrationStatus(MigrationStatus.COMPLETE, MigrationStatus.COMPLETE,
            MigrationStatus.COMPLETE, MigrationStatus.DESCOPED, MigrationStatus.DESCOPED,
            MigrationStatus.COMPLETE);
    assert_GetEffectiveMigrationStatus(MigrationStatus.DESCOPED, MigrationStatus.DESCOPED,
            MigrationStatus.DESCOPED, MigrationStatus.DESCOPED, MigrationStatus.DESCOPED,
            MigrationStatus.DESCOPED);
  }

  private void assert_GetEffectiveMigrationStatus(MigrationStatus expected, MigrationStatus... statusVals) {
    for (int i = 0; i < statusVals.length; i++) {
      mockMigrationRecords.get(i).setStatus(statusVals[i]);
    }
    MigrationStatus status = migrationRecordService.getEffectiveMigrationStatus(Arrays.asList(statusVals));
    assertEquals(expected, status);
  }
}
