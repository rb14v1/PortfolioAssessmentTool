package com.version1.pat.customer.portfolio.link_tables.infracomp;

import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface InfraCompRepository extends JpaRepository<InfraComp, InfraCompId> {

    @Query("FROM InfraComp ic where ic.infrastructure.customer.id = :customerId and ic.component.customer.id = :customerId")
    List<InfraComp> findByCustomerId(Long customerId);

    @Query(value = "SELECT i.id as linkedFromId, i.name as linkedFromName, c.id as linkedToId, c.component_name as linkedToName FROM component_infrastructure ci " +
            "join infrastructures i on i.id = ci.infrastructure_id and i.customer_id = :customerId " +
            "join components c on c.id = ci.component_id and c.customer_id = :customerId", nativeQuery = true)
    List<LinkRecord> findLinkRecordsByCustomerId(Long customerId);
}
