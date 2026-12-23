package com.version1.pat.customer.config;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CustomerConfigService {

  @Autowired
  private CustomerConfigRepository customerConfigRepository;

  @Autowired
  private CustomerRepository customerRepository;


  public String findByMinMax(String type, int value) {
    log.info("Entered into findByMinMax method for type " + type + " and value " + value);
    return customerConfigRepository.findByMinMax(type, value);
  }

  public void copyDefaultCustomerConfig(Long customerId) {
    log.info("Entered into copyDefaultCustomerConfig method for customer " + customerId);
    customerConfigRepository.copyDefaultCustomerConfig(customerId);
  }

  public List<CustomerConfig> getCustomerConfigsForCustomer(Long customerId) {
    log.info("Fetching CustomerConfigs details associated with customer " + customerId);
    return customerConfigRepository.getCustomerConfigs(customerId);
  }

  public List<CustomerConfig> getDefaultCustomerConfigs() {
    log.info("Fetching default CustomerConfigs details... ");
    return customerConfigRepository.getDefaultCustomerConfigs();
  }

  public List<Long> saveCustomerConfigs(List<CustomerConfig> customerConfigList, Long customerId) {
    log.info("Entered into saveCustomerConfigs method for customer " + customerId);
    List<CustomerConfig> customerConfigs = new ArrayList<>();
    Optional<Customer> optionalCustomer = customerRepository.findById(customerId);
    customerConfigList.stream().forEach((customerConfig) -> {
      try {
        customerConfig.setCustomer(optionalCustomer.get());
        customerConfigs.add(customerConfigRepository.save(customerConfig));
      } catch (Exception e) {
        log.error(
            "Error occurred in saveCustomerConfigs method while saving list of customerConfig records "
                + customerConfig.getCode(), e);
        throw new ApiException(e.getLocalizedMessage());
      }
    });
    return customerConfigs.stream().map(CustomerConfig::getId).collect(Collectors.toList());
  }

  void deleteCustomerConfigs(List<Long> CustomerConfigIds, Long customerId) {
    CustomerConfigIds.forEach((CustomerConfig) -> {
      if (customerConfigRepository.findById(CustomerConfig).isEmpty()) {
        throw new ApiException(
            "Invalid config details passed, Id " + CustomerConfig + " not found for customer "
                + customerId);
      }
      log.info("Entered into DeleteCustomerConfigs method for CustomerConfig " + CustomerConfig
          + "for customer " + customerId);
      customerConfigRepository.deleteById(CustomerConfig);
    });
  }
}