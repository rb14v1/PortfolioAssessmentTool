package com.version1.pat.customer.portfolio.application;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.EntityController;
import com.version1.pat.customer.portfolio.EntityService;
import java.util.List;
import javax.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/{customerId}/applications")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class ApplicationController extends EntityController<Application, ApplicationDto> {

  @Autowired
  private ApplicationService applicationService;

  @Override
  protected EntityService<Application, ApplicationDto> getService() {
    return applicationService;
  }

  @GetMapping
  public List<ApplicationDto> getApplicationsForCustomer(@PathVariable @NotNull Long customerId) {
    try {
      log.info("Getting list of application records linked to customer " + customerId);
      return applicationService.getApplicationsForCustomer(customerId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of application records linked to customer "
                      + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/linked-to-infrastructure", params = "infrastructureId")
  public List<Application> getApplicationsForInfrastructure(@PathVariable @NotNull Long customerId,
                                                            @RequestParam @NotNull Long infrastructureId) {
    try {
      log.info("Getting list of application records linked to customer " + customerId
              + " for infrastructure " + infrastructureId);
      return applicationService.getApplicationsForInfrastructure(customerId, infrastructureId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of application records linked to customer "
                      + customerId + " for infrastructure " + infrastructureId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/linked-to-component", params = "componentId")
  public List<Application> getApplicationsForComponent(@PathVariable @NotNull Long customerId,
                                                       @RequestParam @NotNull Long componentId) {
    try {
      log.info("Getting list of application records linked to customer " + customerId
              + " for component " + componentId);
      return applicationService.getApplicationsForComponent(customerId, componentId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of application records linked to customer "
                      + customerId + " for component " + componentId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/linked-to-subCapability", params = "subCapabilityId")
  public List<Application> getApplicationsForSubCapability(@PathVariable @NotNull Long customerId,
                                                       @RequestParam @NotNull Long subCapabilityId) {
    try {
      log.info("Getting list of application records linked to customer " + customerId
              + " for sub capability " + subCapabilityId);
      return applicationService.getApplicationsForSubCapability(customerId, subCapabilityId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of application records linked to customer "
                      + customerId + " for sub capability " + subCapabilityId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/{applicationId}")
  public Application getApplicationById(@PathVariable @NotNull Long customerId,
                                        @PathVariable @NotNull Long applicationId) {
    try {
      log.info(
              "Getting application details linked to customer " + customerId + " for application "
                      + applicationId);
      return applicationService.getApplicationById(customerId, applicationId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting application details linked to customer "
                      + customerId + " for application " + applicationId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/unlinked-to-infrastructure", params = "infrastructureId")
  public List<Application> getUnlinkedApplicationsForInfrastructure(
          @PathVariable @NotNull Long customerId,
          @RequestParam @NotNull Long infrastructureId) {
    try {
      log.info(
              "Getting list of application records unlinked to infrastructure " + infrastructureId);
      return applicationService.getUnlinkedApplicationsForInfrastructure(customerId,
              infrastructureId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of application records unlinked to infrastructure "
                      + infrastructureId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/unlinked-to-component", params = "componentId")
  public List<Application> getUnlinkedApplicationsForComponent(
          @PathVariable @NotNull Long customerId,
          @RequestParam @NotNull Long componentId) {
    try {
      log.info("Getting list of application records unlinked to component " + componentId);
      return applicationService.getUnlinkedApplicationsForComponent(customerId, componentId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of application records unlinked to component "
                      + componentId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/unlinked-to-dependency", params = "dependencyId")
  public List<Application> getUnlinkedApplicationsForDependency(
          @PathVariable @NotNull Long customerId,
          @RequestParam @NotNull Long dependencyId) {
    try {
      log.info("Getting list of application records unlinked to dependency " + dependencyId);
      return applicationService.getUnlinkedApplicationsForDependency(customerId, dependencyId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of application records unlinked to dependency "
                      + dependencyId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/unlinked-to-subCapability", params = "subCapabilityId")
  public List<Application> getUnlinkedApplicationsForSubCapability(@PathVariable @NotNull Long customerId,
                                                           @RequestParam @NotNull Long subCapabilityId) {
    try {
      log.info("Getting list of application records unlinked to customer " + customerId
              + " for sub capability " + subCapabilityId);
      return applicationService.getUnlinkedApplicationsForSubCapability(customerId, subCapabilityId);
    } catch (Exception e) {
      log.error(
              "Exception occurred while getting list of application records unlinked to customer "
                      + customerId + " for sub capability " + subCapabilityId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @DeleteMapping(value = "/{applicationId}")
  public ResponseEntity<Object> deleteApplication(@PathVariable @NotNull Long customerId,
                                                  @PathVariable @NotNull Long applicationId) {
    try {
      log.info(
              "Deleting application " + applicationId + " related to customer " + customerId);
      applicationService.deleteApplication(customerId, applicationId);
      return ResponseEntity.ok("{\"message\":\"Deleted application " + applicationId + " details related to customerId " + customerId + "\"}");
    } catch (Exception e) {
      log.error(
              "Exception occurred while deleting application " + applicationId
                      + " related to customer "
                      + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @PatchMapping("/dependencies")
  public ResponseEntity<Object> linkApplicationsToDependencies(
          @PathVariable @NotNull Long customerId,
          @RequestBody @NotNull List<ApplicationsToDependenciesLinkingDto> applicationsToDependenciesLinkingDto) {
    try {
      log.info(
              "Linking list of dependencies to applications that are associated with customer "
                      + customerId);
      applicationService.linkApplicationsToDependencies(customerId,
              applicationsToDependenciesLinkingDto);
      return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
    } catch (Exception e) {
      log.error(
              "Exception occurred while linking list of dependencies with applications that are associated to customer "
                      + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/unlinked-to-migration")
  public List<Application> getUnlinkedApplicationsToMigration(@PathVariable @NotNull Long customerId) {
    try {
      log.info("Getting list of Application records unlinked to migration");
      return applicationService.getUnlinkedApplicationsForMigration(customerId);
    } catch (Exception e) {
      log.error(
          "Exception occurred while getting list of application records unlinked to migration", e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

}
