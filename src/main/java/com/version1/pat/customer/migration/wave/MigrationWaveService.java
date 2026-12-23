package com.version1.pat.customer.migration.wave;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.migration.MigrationService;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MigrationWaveService {

  private MigrationWaveRepository migrationWaveRepository;

  private ModelMapper modelMapper;

  private MigrationService migrationService;

  private List<MigrationWave> waves = new ArrayList<>();
  private MigrationWave wave;

  @Autowired
  public MigrationWaveService(MigrationService migrationService,
      MigrationWaveRepository migrationWaveRepository, ModelMapper modelMapper) {
    this.migrationService = migrationService;
    this.migrationWaveRepository = migrationWaveRepository;
    this.modelMapper = modelMapper;
  }

  public MigrationWave createWave(MigrationWaveDto migrationWaveDto, Long migrationId,
      Long customerId) {
    MigrationWave migrationWave = new MigrationWave();
    Optional.ofNullable(migrationService.getMigrationById(customerId, migrationId))
        .ifPresentOrElse(fetchedMigration -> {
          migrationWave.setMigration(fetchedMigration);
          modelMapper.map(migrationWaveDto, migrationWave);
          migrationWave.setStatus(MigrationStatus.NOT_STARTED);
          migrationWaveRepository.save(migrationWave);
        }, () -> {
          throw new ApiException(
              "Migration with id " + migrationId + " not present for customer with id "
                  + customerId);
        });
    return migrationWave;
  }

  public List<MigrationWave> getMigrationWaves(Long migrationId, Long customerId) {
    log.info(
        "Inside getMigrationWaves service method for fetching list of migration waves present for migration project "
            + migrationId + " and customer with id " + customerId);
    Optional.ofNullable(migrationWaveRepository.getMigrationWaves(migrationId, customerId))
        .ifPresentOrElse(migrationWaves -> {
          waves = migrationWaves;
        }, () -> {
          throw new ApiException(
              "Migration Waves not present for migration project " + migrationId
                  + " and customer with id " + customerId);
        });
    return waves;
  }

  public MigrationWave getMigrationWaveById(Long customerId, Long migrationId, Long waveId) {
    log.info(
        "Inside getMigrationWaveById service method for fetching migration wave details for customer with id "
            + customerId + " migration with id " + migrationId + " and wave with id " + waveId);
    Optional.ofNullable(
            migrationWaveRepository.getMigrationWaveById(customerId, migrationId, waveId))
        .ifPresentOrElse(migrationWave -> {
          wave = migrationWave;
        }, () -> {
          throw new ApiException(
              "Migration wave with id " + waveId + " is not present for customer with id "
                  + customerId
                  + " and migration with id " + migrationId);
        });
    return wave;
  }

  public void updateMigrationWaveStatus(Long customerId,
      Long migrationId, Long waveId, MigrationStatus status) {
    log.info(
        "Inside updateMigrationWaveStatus service method for updating status of migration wave with id "
            + waveId + " for migration project "
            + migrationId + " and customer with id " + customerId);
    Optional.ofNullable(getMigrationWaveById(customerId, migrationId, waveId))
        .ifPresentOrElse(migrationWave -> {
          MigrationWave wave = migrationWave;
          wave.setStatus(status);
          migrationWaveRepository.save(wave);
        }, () -> {
          throw new ApiException(
              "Migration wave is not present for customer with id " + customerId
                  + " and migration with id " + migrationId);
        });
  }

  public void deleteMigrationWave(Long customerId, Long migrationId, Long waveId) {
    log.info(
        "Inside deleteMigrationWave service method for deleting migration wave details for customer with id "
            + customerId + " migration with id " + migrationId + " and wave with id " + waveId);
    Optional.ofNullable(
            migrationWaveRepository.getMigrationWaveById(customerId, migrationId, waveId))
        .ifPresentOrElse(migrationWave -> {
          migrationWaveRepository.deleteById(waveId);
        }, () -> {
          throw new ApiException(
              "Migration wave with id " + waveId + " is not present for customer with id "
                  + customerId
                  + " and migration with id " + migrationId);
        });
  }

  public void updateMigrationWave(MigrationWaveDto migrationWaveDto, Long customerId,
      Long migrationId, Long waveId) {
    log.info(
        "Inside updateMigrationWave service method for updating migration wave details for "
            + waveId + " and for migration with id "
            + migrationId + " and for customer with id " + customerId);
    Optional.ofNullable(
            migrationWaveRepository.getMigrationWaveById(customerId, migrationId, waveId))
        .ifPresentOrElse(migrationWave -> {
          modelMapper.map(migrationWaveDto, migrationWave);
          migrationWaveRepository.save(migrationWave);
        }, () -> {
          throw new ApiException(
              "Specific migration wave with id " + waveId + " not found for migration with id " + migrationId + " and for customer with id "
                  + customerId);
        });
  }
}
