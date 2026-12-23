package com.version1.pat.customer.migration;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface MigrationRepository extends PagingAndSortingRepository<Migration, Long> {
  @Query("from Migration m join m.project p where p.customer.id=:customerId")
  List<Migration> getMigrations(Long customerId);
  @Query("from Migration m join m.project p where p.customer.id=:customerId and m.id=:migrationId")
  Migration getMigrationById(Long customerId, Long migrationId);
}
