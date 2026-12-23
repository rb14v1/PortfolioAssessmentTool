package com.version1.pat.customer.portfolio.infrastructure;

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
@RequestMapping("/api/customers/{customerId}/infrastructuresToComponents")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class InfrastructuresToComponentsController {
  
  @Autowired
  private InfrastructureService infrastructureService;

  @PatchMapping
  public ResponseEntity<Object> linkInfrastructuresToComponents(
      @PathVariable @NotNull Long customerId,
      @RequestBody @NotNull List<InfrastructuresToComponentsLinkingDto> infrastructuresToComponentsLinkingList) {
    try {
      log.info(
          "Linking list of infrastructures to components that are associated with customer "
              + customerId);
      infrastructureService.linkInfrastructuresToComponents(customerId,
          infrastructuresToComponentsLinkingList);
      return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
    } catch (Exception e) {
      log.error(
          "Exception occurred while linking list of infrastructures with components that are associated to customer "
              + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

}
