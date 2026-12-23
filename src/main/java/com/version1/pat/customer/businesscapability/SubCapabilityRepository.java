package com.version1.pat.customer.businesscapability;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface SubCapabilityRepository extends JpaRepository<SubCapability, Long> {

    @Query("From SubCapability sc join sc.businessCapability bc where bc.id=:businessId")
    List<SubCapability> getSubCapabilitiesForBusiness(Long businessId);

    @Query("From SubCapability sc join sc.businessCapability bc where bc.id=:businessId and sc.id in (select sca.subCapability from SubCapabilityApp sca where sca.application.id=:applicationId)")
    List<SubCapability> getSubCapabilitiesForApplication(Long businessId, Long applicationId);

    @Query("From SubCapability sc join sc.businessCapability bc where bc.id=:capabilityId and sc.id=:subCapabilityId")
    SubCapability getSubCapabilityById(Long capabilityId, Long subCapabilityId);

    @Query("From SubCapability sc join sc.businessCapability bc where bc.id=:capabilityId and sc.id not in (select sca.subCapability from SubCapabilityApp sca where sca.application.id=:applicationId)")
    List<SubCapability> getUnlinkedSubCapabilitiesForApplication(Long capabilityId, Long applicationId);

    @Query("From SubCapability sc join sc.businessCapability bc where bc.id=:capabilityId and sc.id in (:idList)")
    List<SubCapability> getSubCapabilitiesForCapability(Long capabilityId, List<Long> idList);
}
