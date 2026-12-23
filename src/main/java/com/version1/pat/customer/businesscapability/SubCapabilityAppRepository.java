package com.version1.pat.customer.businesscapability;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface SubCapabilityAppRepository extends JpaRepository<SubCapabilityApp, SubCapabilityAppId> {

    @Query("from SubCapabilityApp sca where sca.application.customer.id = :customerId and sca.subCapability.businessCapability.customer.id = :customerId")
    List<SubCapabilityApp> findByCustomerId(Long customerId);

}
