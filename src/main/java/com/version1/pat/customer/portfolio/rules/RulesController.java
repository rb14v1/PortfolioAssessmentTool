package com.version1.pat.customer.portfolio.rules;

import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/customers/{customerId}/rules")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class RulesController {

  @Autowired
  private RulesService rulesService;

  @PutMapping
  public ResponseEntity<Object> applyRules(@PathVariable @NotNull Long customerId, @RequestParam(required = false) Long documentId) {
    try {
      log.info(
          "Applying rules for all entities which are present in the customer " + customerId + " for document " + documentId);
      rulesService.applyRules(customerId, documentId);
      return new ResponseEntity<Object>(
          "Rules applied successfully for all entities which are present in the customer "
              + customerId, HttpStatus.CREATED);
    } catch (Exception e) {
      log.error("Exception occurred while applying rules for customer " + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

}
