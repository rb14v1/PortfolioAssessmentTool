package com.version1.pat.customer.migration.wave.migrationrecord;

import com.version1.pat.customer.migration.wave.MigrationWave;
import com.version1.pat.customer.migration.wave.MigrationWaveTest;
import com.version1.pat.customer.portfolio.EntityType;

public class MigrationRecordTest {

  public static MigrationRecord getMockMigrationRecord() {
    MigrationRecord migrationRecord = new MigrationRecord();
    MigrationWave migrationWave = MigrationWaveTest.getMockMigrationWave();
    migrationRecord.setMigrationWave(migrationWave);
    migrationRecord.setId(1L);
    migrationRecord.setPortfolioEntityId(2L);
    migrationRecord.setPortfolioEntityType(EntityType.APPLICATION);
    migrationRecord.setStatus(MigrationStatus.NOT_STARTED);
    return migrationRecord;
  }
}
