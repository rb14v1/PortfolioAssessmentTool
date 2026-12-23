package com.version1.pat.customer.migration.wave;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.version1.pat.customer.migration.Migration;
import com.version1.pat.customer.migration.MigrationService;
import com.version1.pat.customer.migration.MigrationTest;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;

@ExtendWith(MockitoExtension.class)
public class MigrationWaveServiceTest {

  @Mock
  private MigrationWaveRepository migrationWaveRepository;
  @Mock
  private MigrationService migrationService;
  private MigrationWaveService migrationWaveService;

  private MigrationWave mockMigrationWave = null;

  private Migration mockMigration = new Migration();
  private MigrationWaveDto mockMigrationWaveDto = new MigrationWaveDto();

  @BeforeEach
  public void setUp() {
    ModelMapper modelMapper = new ModelMapper();
    migrationWaveService = new MigrationWaveService(migrationService, migrationWaveRepository,
        modelMapper);
    modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
    modelMapper.getConfiguration().setSkipNullEnabled(true);
    mockMigrationWave = MigrationWaveTest.getMockMigrationWave();
    mockMigration = MigrationTest.getMockMigration();
    List<MigrationWave> waves = new ArrayList<>();
    waves.add(mockMigrationWave);
    mockMigration.setWaves(waves);
    mockMigrationWaveDto.setName("Test Wave");
    mockMigrationWaveDto.setStatus(MigrationStatus.IN_PROGRESS.toString());
  }

  @Test
  public void testCreateMigrationWave() {
    MigrationWaveDto migrationWaveDto = new MigrationWaveDto();
    migrationWaveDto.setName("test");
    migrationWaveDto.setStatus("test");

    when(migrationService.getMigrationById(1L, 1L)).thenReturn(mockMigration);

    MigrationWave actual = migrationWaveService.createWave(migrationWaveDto, 1L, 1L);
    verify(migrationWaveRepository, times(1)).save(any());
  }

  @Test
  public void testGetMigrationWaves() {
    when(migrationWaveRepository.getMigrationWaves(1L, 1L)).thenReturn(mockMigration.getWaves());
    List<MigrationWave> actual = migrationWaveService.getMigrationWaves(mockMigration.getId(), 1L);
    verify(migrationWaveRepository, times(1)).getMigrationWaves(1L, 1L);
    assertEquals(1, actual.size());
    assertEquals("test", actual.get(0).getName());
  }

  @Test
  public void testGetMigrationWaveById() {
    when(migrationWaveRepository.getMigrationWaveById(1L, 1L, 1L)).thenReturn(
        mockMigration.getWaves().get(0));
    MigrationWave actual = migrationWaveService.getMigrationWaveById(1L, 1L, 1L);
    verify(migrationWaveRepository, times(1)).getMigrationWaveById(1L, 1L, 1L);
    assertEquals("test", actual.getName());
  }

  @Test
  public void updateMigrationWaveStatus() {
    when(migrationWaveRepository.getMigrationWaveById(1L, 1L, 1L)).thenReturn(
        mockMigration.getWaves().get(0));
    migrationWaveService.updateMigrationWaveStatus(1L, 1L, 1L, MigrationStatus.IN_PROGRESS);
    verify(migrationWaveRepository, times(1)).save(any(MigrationWave.class));
    assertEquals(MigrationStatus.IN_PROGRESS, mockMigration.getWaves().get(0).getStatus());
  }

  @Test
  public void testUpdateMigrationWave() {

    when(migrationWaveRepository.getMigrationWaveById(1L, 1L, 1L)).thenReturn(
        mockMigration.getWaves().get(0));

    migrationWaveService.updateMigrationWave(mockMigrationWaveDto, 1L, mockMigration.getId(), 1L);

    verify(migrationWaveRepository, times(1)).getMigrationWaveById(1L, 1L, 1L);
    verify(migrationWaveRepository, times(1)).save(any());
  }

  @Test
  public void testDeleteMigrationWave() {

    when(migrationWaveRepository.getMigrationWaveById(1L, 1L, 1L)).thenReturn(
        mockMigration.getWaves().get(0));

    migrationWaveService.deleteMigrationWave(1L, mockMigration.getId(), 1L);

    verify(migrationWaveRepository, times(1)).getMigrationWaveById(1L, 1L, 1L);
    verify(migrationWaveRepository, times(1)).deleteById(1L);
  }
}
