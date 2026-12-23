package com.version1.pat.carboncalculator.carbonfootprint;

import javax.transaction.Transactional;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
public interface CarbonFootprintRepository extends PagingAndSortingRepository<CarbonFootprint, Long> {

    @Query(value = "select client_id from carbon_footprint where customer_id=:customerId fetch first 1 rows only", nativeQuery = true)
    String findExistingClientId(Long customerId);

    @Query(value =
        "select * from carbon_footprint where customer_id=:customerId and infrastructure_id=:infrastructureId and " +
            "year=:year fetch first 1 rows only", nativeQuery = true)
    CarbonFootprint findByInfrastructureIdAndYear(Long customerId, Integer year, Long infrastructureId);

    @Query(value = "select * from carbon_footprint where customer_id=:customerId and infrastructure_id=:infrastructureId", nativeQuery = true)
    List<CarbonFootprint> findByInfrastructureId(Long customerId, Long infrastructureId);

    @Query(value = "select * from carbon_footprint where customer_id=:customerId", nativeQuery = true)
    List<CarbonFootprint> getCarbonFootprintForCustomer(Long customerId);
}
