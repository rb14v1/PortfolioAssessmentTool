package com.version1.pat.customer.businesscapability;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface BusinessCapabilityRepository extends JpaRepository<BusinessCapability, Long> {

    @Query("From BusinessCapability bc join bc.customer c where c.id=:customerId")
    List<BusinessCapability> getbusinesscapabilitiesforcustomer(Long customerId);

    @Query("From BusinessCapability bc join bc.customer c where c.id=:customerId and bc.id in (:idList)")
    List<BusinessCapability> getBusinessCapabilitiesForDeletion(Long customerId, List<Long> idList);
}
