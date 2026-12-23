package com.version1.pat.customer.portfolio.infrastructure;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.EntityController;
import com.version1.pat.customer.portfolio.EntityService;
import java.util.List;
import javax.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/{customerId}/infrastructures")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class InfrastructureController extends EntityController<Infrastructure, InfrastructureDto> {

  @Autowired
  private InfrastructureService infrastructureService;

  @Override
  protected EntityService<Infrastructure, InfrastructureDto> getService() {
    return infrastructureService;
  }

  @GetMapping
  public List<Infrastructure> getInfrastructuresForCustomer(
          @PathVariable @NotNull Long customerId) {
    try {
      log.info("Getting list of infrastructure records linked to customer " + customerId);
      return infrastructureService.getInfrastructuresForCustomer(customerId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of infrastructure records linked to customer "
                      + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/linked-to-application", params = "applicationId")
  public List<Infrastructure> getInfrastructuresForApplication(
          @PathVariable @NotNull Long customerId,
          @RequestParam @NotNull Long applicationId) {
    try {
      log.info("Getting list of infrastructure records linked to customer " + customerId
              + " for application " + applicationId);
      return infrastructureService.getInfrastructuresForApplication(customerId, applicationId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of infrastructure records linked to customer "
                      + customerId + " for application " + applicationId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/linked-to-component", params = "componentId")
  public List<Infrastructure> getInfrastructuresForComponent(
          @PathVariable @NotNull Long customerId,
          @RequestParam @NotNull Long componentId) {
    try {
      log.info("Getting list of infrastructure records linked to customer " + customerId
              + " for component " + componentId);
      return infrastructureService.getInfrastructuresForComponent(customerId, componentId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of infrastructure records linked to customer "
                      + customerId + " for component " + componentId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/{infrastructureId}")
  public Infrastructure getInfrastructureById(@PathVariable @NotNull Long customerId,
                                              @PathVariable @NotNull Long infrastructureId) {
    try {
      log.info("Getting infrastructure details linked to customer " + customerId
              + " for infrastructure " + infrastructureId);
      return infrastructureService.getInfrastructureById(customerId, infrastructureId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting infrastructure details linked to customer "
                      + customerId + " for infrastructure " + infrastructureId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/unlinked-to-application", params = "applicationId")
  public List<Infrastructure> getUnlinkedInfrastructuresForApplication(
          @PathVariable @NotNull Long customerId,
          @RequestParam @NotNull Long applicationId) {
    try {
      log.info(
              "Getting list of infrastructure records unlinked to application " + applicationId
                      + " for customer " + customerId);
      return infrastructureService.getUnlinkedInfrastructuresForApplication(customerId,
              applicationId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of infrastructure records unlinked to application "
                      + applicationId + " for customer " + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/unlinked-to-component", params = "componentId")
  public List<Infrastructure> getUnlinkedInfrastructuresForComponent(
          @PathVariable @NotNull Long customerId,
          @RequestParam @NotNull Long componentId) {
    try {
      log.info("Getting list of infrastructure records unlinked to component " + componentId
              + " for customer " + customerId);
      return infrastructureService.getUnlinkedInfrastructuresForComponent(customerId, componentId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of infrastructure records unlinked to component "
                      + componentId + " for customer " + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @DeleteMapping(value = "/{infrastructureId}")
  public ResponseEntity<Object> deleteInfrastructure(@PathVariable @NotNull Long customerId,
                                                     @PathVariable @NotNull Long infrastructureId) {
    try {
      log.info(
              "Deleting infrastructure " + infrastructureId + " related to customer " + customerId);
      infrastructureService.deleteInfrastructure(customerId, infrastructureId);
      return ResponseEntity.ok("{\"message\":\"Deleted infrastructure " + infrastructureId + " details related to customerId " + customerId + "\"}");
    } catch (Exception e) {
      log.error(
              "Exception occurred while deleting infrastructure " + infrastructureId
                      + " related to customer "
                      + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/unlinked-to-migration")
  public List<Infrastructure> getUnlinkedInfrastructuresToMigration(@PathVariable @NotNull Long customerId) {
    try {
      log.info("Getting list of infrastructure records unlinked to migration");
      return infrastructureService.getUnlinkedInfrastructuresForMigration(customerId);
    } catch (Exception e) {
      log.error(
          "Exception occurred while getting list of infrastructure records unlinked to migration", e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }
}