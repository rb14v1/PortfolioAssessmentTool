package com.version1.pat.customer.portfolio.application.technology;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;

@Repository
@Transactional
public interface TechnologyRepository extends PagingAndSortingRepository<Technology, Long> {

    @Query("from Technology t join t.application a where a.id=:applicationId")
    List<Technology> getTechnologiesForApplication(Long applicationId);

}
