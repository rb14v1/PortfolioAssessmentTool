package com.version1.pat.customer.portfolio.datacentre;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface DataCentreRepository extends PagingAndSortingRepository<DataCentre, Long>  {
    @Query("From DataCentre dc join dc.customer d where d.id=:customerId")
    List<DataCentre> getDataCentres(Long customerId);
}
