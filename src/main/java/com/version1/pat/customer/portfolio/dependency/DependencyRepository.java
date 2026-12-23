package com.version1.pat.customer.portfolio.dependency;

import javax.transaction.Transactional;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface DependencyRepository extends PagingAndSortingRepository<Dependency, Long> {

  @Query("select count(dep.id) from Dependency dep join dep.customer d where d.id=:disocveryId")
  Long getDependencyCount(Long disocveryId);

  @Query("select d from Dependency d join d.customer disc where disc.id=:customerId and d.id not in (select d.id from Dependency d join d.application a where a.id=:applicationId)")
  List<Dependency> getUnlinkedDependenciesForApplication(Long customerId, Long applicationId);

  @Query("select d from Dependency d join d.customer disc where disc.id=:customerId")
  List<Dependency> getDependenciesForCustomer(Long customerId);

  @Query("select d from Dependency d join d.customer disc where disc.id=:customerId and d.id in (select d.id from Dependency d join d.application a where a.id=:applicationId)")
  List<Dependency> getDependenciesForApplication(Long customerId, Long applicationId);

}
