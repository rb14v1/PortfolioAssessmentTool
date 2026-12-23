package com.version1.pat.customer.migration.wave;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface MigrationWaveRepository extends PagingAndSortingRepository<MigrationWave, Long> {
  @Query("from MigrationWave w join w.migration m join m.project p where m.id=:migrationId and p.customer.id=:customerId")
  List<MigrationWave> getMigrationWaves(Long migrationId, Long customerId);
  @Query("from MigrationWave w join w.migration m join m.project p where m.id=:migrationId and p.customer.id=:customerId and w.id=:waveId")
  MigrationWave getMigrationWaveById(Long customerId, Long migrationId, Long waveId);
}
