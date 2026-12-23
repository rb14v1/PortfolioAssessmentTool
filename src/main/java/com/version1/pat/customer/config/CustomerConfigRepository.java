package com.version1.pat.customer.config;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
interface CustomerConfigRepository extends PagingAndSortingRepository<CustomerConfig, Long> {

  @Query(value = "select * from customer_configs where customer_id=:customerId and type=:type and lower(label)=':label' fetch first 1 rows only", nativeQuery = true)
  Optional<CustomerConfig> findByLabel(Long customerId, String type, String label);

  @Query("select d.label from CustomerConfig d where d.type=:type and d.min >=:value and d.max <=:value ")
  String findByMinMax(String type, int value);

  @Modifying
  @Query(value = "insert into customer_configs (description,code,min,max,type,sort_order,label,rating,customer_id) select description,code,min,max,type,sort_order,label,rating,:customerId from customer_configs where customer_id is null", nativeQuery = true)
  void copyDefaultCustomerConfig(Long customerId);

  @Query("select dc from CustomerConfig dc join dc.customer d where d.id=:customerId")
  List<CustomerConfig> getCustomerConfigs(Long customerId);

  @Query(value = "select * from customer_configs where customer_id is null", nativeQuery = true)
  List<CustomerConfig> getDefaultCustomerConfigs();
}
