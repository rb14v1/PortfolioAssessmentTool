package com.version1.pat.customer.portfolio.link_tables.appinfra;

import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface AppInfraRepository extends JpaRepository<AppInfra, AppInfraId > {

    @Query("FROM AppInfra ai where ai.application.customer.id = :customerId and ai.infrastructure.customer.id = :customerId")
    List<AppInfra> findByCustomerId(Long customerId);

    @Query(value ="SELECT a.id as linkedFromId, a.name as linkedFromName, i.id as linkedToId, i.name as linkedToName FROM infrastructure_application  ia " +
            "join applications a on a.id = ia.application_id and a.customer_id = :customerId " +
            "join infrastructures i on i.id = ia.infrastructure_id and a.customer_id = :customerId", nativeQuery = true)
    List<LinkRecord> findLinkRecordsByCustomerId(Long customerId);
}
