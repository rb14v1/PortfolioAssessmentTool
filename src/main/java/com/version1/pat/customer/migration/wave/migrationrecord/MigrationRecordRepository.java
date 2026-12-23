package com.version1.pat.customer.migration.wave.migrationrecord;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface MigrationRecordRepository extends
    PagingAndSortingRepository<MigrationRecord, Long> {

  @Query("from MigrationRecord mr join mr.migrationWave w join w.migration m join m.project p where w.id=:waveId and w.migration.id=:migrationId and p.customer.id=:customerId")
  List<MigrationRecord> getMigrationRecords(Long customerId, Long migrationId, Long waveId);

  @Query(value = "select m.status from migration_records m where m.portfolio_entity_id in :idList and m.portfolio_entity_type = :type", nativeQuery = true)
  List<MigrationStatus> getMigrationStatus(List<Long> idList, String type);
}
