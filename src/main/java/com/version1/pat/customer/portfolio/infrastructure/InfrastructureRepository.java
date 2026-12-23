package com.version1.pat.customer.portfolio.infrastructure;

import java.util.List;
import javax.transaction.Transactional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface InfrastructureRepository extends PagingAndSortingRepository<Infrastructure, Long> {

  @Query("select count(i.id) from Infrastructure i join i.customer d where d.id=:customerId")
  Long getInfrastructureCount(Long customerId);

  @Query("select i from Infrastructure i join i.customer d where d.id=:customerId and i.id not in (select ic.infrastructure from InfraComp ic where ic.component.id=:componentId)")
  List<Infrastructure> getUnlinkedInfrastructuresForComponent(Long customerId, Long componentId);

  @Query("from Infrastructure i join i.customer d where d.id=:customerId and i.id not in (select ai.infrastructure from AppInfra ai where ai.application.id=:applicationId)")
  List<Infrastructure> getUnlinkedInfrastructuresForApplication(Long customerId,
      Long applicationId);

  @Query("from Infrastructure i join i.customer d where d.id=:customerId")
  List<Infrastructure> getInfrastructuresForCustomer(Long customerId);

  @Query("from Infrastructure i join i.customer d where d.id=:customerId and i.id in (select ai.infrastructure from AppInfra ai where ai.application.id=:applicationId)")
  List<Infrastructure> getInfrastructuresForApplication(Long customerId, Long applicationId);

  @Query("from Infrastructure i join i.customer d where d.id=:customerId and i.id in (select ic.infrastructure from InfraComp ic where ic.component.id=:componentId)")
  List<Infrastructure> getInfrastructuresForComponent(Long customerId, Long componentId);

  @Query("from Infrastructure i join i.customer d where d.id=:customerId and i.inScope=true and i.id not in (select mr.portfolioEntityId from MigrationRecord mr where mr.portfolioEntityType='INFRASTRUCTURE')")
  List<Infrastructure> getUnlinkedInfrastructuresForMigration(Long customerId);

  @Query("from Infrastructure i join i.customer d where d.id=:customerId and i.inScope=true and i.id in (select mr.portfolioEntityId from MigrationRecord mr where mr.portfolioEntityType='INFRASTRUCTURE')")
  List<Infrastructure> getLinkedInfrastructuresForMigration(Long customerId);

}
