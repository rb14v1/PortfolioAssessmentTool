package com.version1.pat.customer;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Transactional
public interface CustomerRepository extends JpaRepository<Customer, Long> {

  @Query("SELECT COUNT(id) from Customer")
  public String getCount();

  @Query(value = "select * from customers where id in (select customer_id from customer_users where user_email = :userEmail)", nativeQuery = true)
  public List<Customer> getAllLinkedCustomers(String userEmail);
}
