package com.version1.pat.customer.user;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerUsersRepository extends JpaRepository<CustomerUser, CustomerUserId> {
}
