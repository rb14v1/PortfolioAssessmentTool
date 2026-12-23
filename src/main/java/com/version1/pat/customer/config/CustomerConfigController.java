package com.version1.pat.customer.config;

import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class CustomerConfigController {

  @Autowired
  private CustomerConfigService customerConfigService;


  @GetMapping("/{customerId}/configs")
  @PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
  public List<CustomerConfig> getCustomerConfigsForCustomer(
      @PathVariable @NotNull Long customerId) {
    try {
      log.info(
          "Getting list of CustomerConfigs details associated with customerId  " + customerId);
      return customerConfigService.getCustomerConfigsForCustomer(customerId);
    } catch (Exception e) {
      log.error("Failed to get list of CustomerConfigs details associated with customerId "
          + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping("/default/configs")
  @PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
  public List<CustomerConfig> getDefaultCustomerConfigs() {
    try {
      log.info("Getting list of default CustomerConfigs details ");
      return customerConfigService.getDefaultCustomerConfigs();
    } catch (Exception e) {
      log.error("Failed to get list of default CustomerConfigs details ", e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @PostMapping("/{customerId}/configs")
  @PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
  public ResponseEntity<List<Long>> saveCustomerConfigs(
      @RequestBody @NotEmpty List<CustomerConfig> customerConfigList,
      @PathVariable @NotNull Long customerId) {
    try {
      log.info("Saving CustomerConfig details related to customerId " + customerId);
      return ResponseEntity.ok(customerConfigService.saveCustomerConfigs(customerConfigList, customerId));
    } catch (Exception e) {
      log.error(
          "Exception occurred while saving custom CustomerConfigs details related to customerId "
              + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @DeleteMapping("/{customerId}/configs")
  @PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
  public ResponseEntity<Object> deleteCustomerConfigs(
      @RequestBody @NotEmpty List<Long> CustomerConfigIds,
      @PathVariable @NotNull Long customerId) {
    try {
      log.info("Deleting CustomerConfigs " + CustomerConfigIds + " associated with customer " + customerId);
      customerConfigService.deleteCustomerConfigs(CustomerConfigIds, customerId);
      return ResponseEntity.ok("{\"message\":\"Deleted CustomerConfigs details related to customerId " + customerId + "\"}");
    } catch (Exception e) {
      log.error(
          "Exception occurred while deleting CustomerConfigs " + CustomerConfigIds + " associated with customer "
              + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }
}