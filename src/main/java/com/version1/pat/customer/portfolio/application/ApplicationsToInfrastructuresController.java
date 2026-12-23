package com.version1.pat.customer.portfolio.application;

import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/api/customers/{customerId}/applicationsToInfrastructures")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class ApplicationsToInfrastructuresController {
  
  @Autowired
  private ApplicationService applicationService;

  @PatchMapping
  public ResponseEntity<Object> linkApplicationsToInfrastructures(
      @PathVariable @NotNull Long customerId,
      @RequestBody @NotNull List<ApplicationToInfrastructureLinkingDto> applicationToInfrastructureLinkingList) {
    try {
      log.info(
          "Linking list of infrastructures to applications that are associated with customer "
              + customerId);
      applicationService.linkApplicationsToInfrastructures(customerId,
          applicationToInfrastructureLinkingList);
      return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
    } catch (Exception e) {
      log.error(
          "Exception occurred while linking list of infrastructure with applications that are associated to customer "
              + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

}
