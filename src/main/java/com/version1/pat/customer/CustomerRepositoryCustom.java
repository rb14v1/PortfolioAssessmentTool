package com.version1.pat.customer;

import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;

@Repository
@Transactional
public interface CustomerRepositoryCustom {

    Customer eagerFindById(Long customerId);
}
