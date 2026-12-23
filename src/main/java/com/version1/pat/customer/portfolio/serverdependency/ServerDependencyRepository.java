package com.version1.pat.customer.portfolio.serverdependency;


import java.util.List;
import javax.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface ServerDependencyRepository extends JpaRepository<ServerDependency, Long> {

  @Query("From ServerDependency sd join sd.customer c where c.id=:customerId")
  List<ServerDependency> getServerDependenciesForCustomer(Long customerId);

}