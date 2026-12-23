package com.version1.pat.customer.portfolio.component;

import java.util.List;
import javax.transaction.Transactional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface ComponentRepository extends PagingAndSortingRepository<Component, Long> {

  @Query("select count(c.id) from Component c join c.customer d where d.id=:disocveryId")
  Long getComponentCount(Long disocveryId);

  @Query("select c from Component c join c.customer d where d.id=:customerId and c.id not in (select ic.component from InfraComp ic where ic.infrastructure.id=:infrastructureId)")
  List<Component> getUnlinkedComponentsForInfrastructure(Long customerId, Long infrastructureId);

  @Query("select c from Component c join c.customer d where d.id=:customerId and c.id not in (select ac.component from AppComp ac where ac.application.id=:applicationId)")
  List<Component> getUnlinkedComponentsForApplication(Long customerId, Long applicationId);

  @Query("from Component c join c.customer d where d.id=:customerId")
  List<Component> getComponentsForCustomer(Long customerId);

  @Query("from Component c join c.customer d where d.id=:customerId and c.id in (select ic.component from InfraComp ic where ic.infrastructure.id=:infrastructureId)")
  List<Component> getComponentsForInfrastructure(Long customerId, Long infrastructureId);

  @Query("from Component c join c.customer d where d.id=:customerId and c.id in (select ac.component from AppComp ac where ac.application.id=:applicationId)")
  List<Component> getComponentsForApplication(Long customerId, Long applicationId);

  @Query("from Component c join c.customer d where d.id=:customerId and c.id not in (select mr.portfolioEntityId from MigrationRecord mr where mr.portfolioEntityType='COMPONENT')")
  List<Component> getUnlinkedComponentsForMigration(Long customerId);

  @Query("from Component c join c.customer d where d.id=:customerId and c.id in (select mr.portfolioEntityId from MigrationRecord mr where mr.portfolioEntityType='COMPONENT')")
  List<Component> getLinkedComponentsForMigration(Long customerId);

}
