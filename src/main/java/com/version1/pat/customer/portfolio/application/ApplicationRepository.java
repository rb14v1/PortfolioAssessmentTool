package com.version1.pat.customer.portfolio.application;

import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import java.math.BigDecimal;
import java.util.List;
import javax.transaction.Transactional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface ApplicationRepository extends PagingAndSortingRepository<Application, Long> {

  @Query("select count(c.id) from Component c where c.id in (select ac.component from AppComp ac where ac.application.id=:aid)")
  Long getComponentCount(Long aid);

  @Query("select count(i.id) from Infrastructure i where i.id in (select ai.infrastructure from AppInfra ai where ai.application.id=:aid)")
  Long getInfrastructureCount(Long aid);

  @Query("select count(c.id) from Component c where c.id in (select ac.component from AppComp ac where ac.application.id=:aid) and c.componentType = 'database'")
  Long getDatabaseCount(Long aid);

  @Query("select coalesce(sum(c.databaseSize),0) from Component c where c.id in (select ac.component from AppComp ac where ac.application.id=:aid)")
  BigDecimal getSumOfDatabaseSize(Long aid);

  @Query("select count(d.id) from Dependency d join d.application a where a.id=:aid")
  Long getDependencyCount(Long aid);

  @Query("select count(a.id) from Application a join a.customer d where d.id=:customerId")
  Long getApplicationCount(Long customerId);

  @Query("from Application a join a.customer d where d.id=:customerId and a.id not in (select ai.application from AppInfra ai where ai.infrastructure.id=:infrastructureId)")
  List<Application> getUnlinkedApplicationsForInfrastructure(Long customerId,
      Long infrastructureId);

  @Query("select a from Application a join a.customer d where d.id=:customerId and a.id not in (select ac.application from AppComp ac where ac.component.id=:componentId)")
  List<Application> getUnlinkedApplicationsForComponent(Long customerId, Long componentId);

  @Query("select a from Application a join a.customer d where d.id=:customerId and a.id not in (select a.id from Application a join a.dependencies d where d.id=:dependencyId)")
  List<Application> getUnlinkedApplicationsForDependency(Long customerId, Long dependencyId);

  @Query("select coalesce(sum(i.tier1StorageCount+i.tier2StorageCount+i.tier3StorageCount+i.tier4StorageCount),0) from Infrastructure i where i.id in (select ai.infrastructure from AppInfra ai where ai.application.id=:aid)")
  Long getSumOfTierStorage(Long aid);

  @Query("from Application a join a.customer d where d.id=:customerId")
  List<Application> getApplicationsForCustomer(Long customerId);

  @Query("from Application a join a.customer d where d.id=:customerId and a.id in (select ai.application from AppInfra ai where ai.infrastructure.id=:infrastructureId)")
  List<Application> getApplicationsForInfrastructure(Long customerId, Long infrastructureId);

  @Query("from Application a join a.customer d where d.id=:customerId and a.id in (select ac.application from AppComp ac where ac.component.id=:componentId)")
  List<Application> getApplicationsForComponent(Long customerId, Long componentId);

  @Query(value = "SELECT a.id as linkedFromId, a.name as linkedFromName, d.id as linkedToId, '' as " +
      "linkedToName FROM applications a " +
          "join dependencies d on d.application_id = a.id " +
          "where a.customer_id = :customerId", nativeQuery = true)
  List<LinkRecord> findAppDependencyLinkRecordsByCustomerId(Long customerId);

  @Query("from Application a join a.customer d where d.id=:customerId and a.inScope=true and a.id not in (select mr.portfolioEntityId from MigrationRecord mr where mr.portfolioEntityType='APPLICATION')")
  List<Application> getUnlinkedApplicationsForMigration(Long customerId);

  @Query("from Application a join a.customer d where d.id=:customerId and a.inScope=true and a.id in (select mr.portfolioEntityId from MigrationRecord mr where mr.portfolioEntityType='APPLICATION')")
  List<Application> getLinkedApplicationsForMigration(Long customerId);

  @Query("from Application a join a.customer d where d.id=:customerId and a.id in (select sca.application from SubCapabilityApp sca where sca.subCapability.id=:subCapabilityId)")
  List<Application> getApplicationsForSubCapability(Long customerId, Long subCapabilityId);

  @Query("from Application a join a.customer d where d.id=:customerId and a.id not in (select sca.application from SubCapabilityApp sca where sca.subCapability.id=:subCapabilityId)")
  List<Application> getUnlinkedApplicationsForSubCapability(Long customerId, Long subCapabilityId);
}