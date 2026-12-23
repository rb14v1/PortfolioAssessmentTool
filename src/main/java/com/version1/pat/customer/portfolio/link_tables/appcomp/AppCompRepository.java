package com.version1.pat.customer.portfolio.link_tables.appcomp;

import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface AppCompRepository extends JpaRepository<AppComp, AppCompId > {

    @Query("FROM AppComp ac where ac.application.customer.id = :customerId and ac.component.customer.id = :customerId")
    List<AppComp> findByCustomerId(Long customerId);

    @Query(value = "SELECT a.id as linkedFromId, a.name as linkedFromName, c.id as linkedToId, c.component_name as linkedToName FROM component_application ca " +
            "join applications a on a.id = ca.application_id and a.customer_id = :customerId " +
            "join components c on c.id = ca.component_id and c.customer_id = :customerId", nativeQuery = true)
    List<LinkRecord> findLinkRecordsByCustomerId(Long customerId);
}
