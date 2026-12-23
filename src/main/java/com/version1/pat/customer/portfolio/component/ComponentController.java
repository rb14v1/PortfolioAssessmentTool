package com.version1.pat.customer.portfolio.component;

import com.version1.pat.customer.portfolio.EntityController;
import com.version1.pat.customer.portfolio.EntityService;
import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.application.Application;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/api/customers/{customerId}/components")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class ComponentController extends EntityController<Component, ComponentDto> {

    @Autowired
    private ComponentService componentService;

    @Override
    protected EntityService<Component, ComponentDto> getService() {
        return componentService;
    }

    @GetMapping
    public List<Component> getComponentsForCustomer(@PathVariable @NotNull Long customerId) {
        try {
            log.info("Getting list of component records linked to customer " + customerId);
            return componentService.getComponentsForCustomer(customerId);
        } catch (Exception e) {
            log.error("Exception occurred while getting list of component records linked to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/linked-to-infrastructure", params = "infrastructureId")
    public List<Component> getComponentsForInfrastructure(@PathVariable @NotNull Long customerId, @RequestParam @NotNull Long infrastructureId) {
        try {
            log.info("Getting list of component records linked to customer " + customerId + " for infrastructure " + infrastructureId);
            return componentService.getComponentsForInfrastructure(customerId, infrastructureId);
        } catch (Exception e) {
            log.error("Exception occurred while getting list of component records linked to customer " + customerId + " for infrastructure " + infrastructureId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/linked-to-application", params = "applicationId")
    public List<Component> getComponentsForApplication(@PathVariable @NotNull Long customerId, @RequestParam @NotNull Long applicationId) {
        try {
            log.info("Getting list of component records linked to customer " + customerId + " for application " + applicationId);
            return componentService.getComponentsForApplication(customerId, applicationId);
        } catch (Exception e) {
            log.error("Exception occurred while getting list of component records linked to customer " + customerId + " for application " + applicationId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/{componentId}")
    public Component getComponentById(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long componentId) {
        try {
            log.info("Getting component details linked to customer " + customerId + " for component " + componentId);
            return componentService.getComponentById(customerId, componentId);
        } catch (Exception e) {
            log.error("Exception occurred while getting component details linked to customer " + customerId + " for component " + componentId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/unlinked-to-infrastructure", params = "infrastructureId")
    public List<Component> getUnlinkedComponentsForInfrastructure(@PathVariable @NotNull Long customerId, @RequestParam @NotNull Long infrastructureId) {
        try {
            log.info("Getting list of component records unlinked to infrastructure " + infrastructureId + " for customer " + customerId);
            return componentService.getUnlinkedComponentsForInfrastructure(customerId, infrastructureId);
        } catch (Exception e) {
            log.error("Exception occurred while getting list of component records unlinked to infrastructure " + infrastructureId + " for customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/unlinked-to-application", params = "applicationId")
    public List<Component> getUnlinkedComponentsForApplication(@PathVariable @NotNull Long customerId, @RequestParam @NotNull Long applicationId) {
        try {
            log.info("Getting list of component records unlinked to application " + applicationId + " for customer " + customerId);
            return componentService.getUnlinkedComponentsForApplication(customerId, applicationId);
        } catch (Exception e) {
            log.error("Exception occurred while getting list of component records unlinked to application " + applicationId + " for customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @DeleteMapping(value = "/{componentId}")
    public ResponseEntity<Object> deleteComponent(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long componentId) {
        try {
            log.info("Deleting component " + componentId + " related to customer " + customerId);
            componentService.deleteComponent(customerId, componentId);
            return ResponseEntity.ok("{\"message\":\"Deleted component " + componentId + " details related to customerId " + customerId + "\"}");
        } catch (Exception e) {
            log.error("Exception occurred while deleting component " + componentId + " related to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/unlinked-to-migration")
    public List<Component> getUnlinkedComponentsToMigration(@PathVariable @NotNull Long customerId) {
        try {
            log.info("Getting list of Component records unlinked to migration");
            return componentService.getUnlinkedComponentsForMigration(customerId);
        } catch (Exception e) {
            log.error(
                "Exception occurred while getting list of component records unlinked to migration", e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
