package com.version1.pat.customer.migration.wave.migrationrecord;

import com.version1.pat.customer.portfolio.EntityType;

public class MigrationRecordDetailTest {

  public static MigrationRecordDetail getMockMigrationRecordDetail() {
    MigrationRecordDetail migrationRecordDetail = new MigrationRecordDetail();
    migrationRecordDetail.setStatus(MigrationStatus.NOT_STARTED.toString());
    migrationRecordDetail.setEnvironment("");
    migrationRecordDetail.setName("");
    migrationRecordDetail.setPortfolioEntityType(EntityType.INFRASTRUCTURE.toString());
    return migrationRecordDetail;
  }
}
