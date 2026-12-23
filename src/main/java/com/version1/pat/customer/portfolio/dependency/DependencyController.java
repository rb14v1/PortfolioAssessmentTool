package com.version1.pat.customer.portfolio.dependency;

import com.version1.pat.customer.portfolio.EntityController;
import com.version1.pat.customer.portfolio.EntityService;
import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/api/customers/{customerId}/dependencies")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class DependencyController extends EntityController<Dependency, DependencyDto> {

    @Autowired
    private DependencyService dependencyService;

    @Override
    protected EntityService<Dependency, DependencyDto> getService() {
        return dependencyService;
    }

    @GetMapping
    public List<Dependency> getDependenciesForCustomer(@PathVariable @NotNull Long customerId) {
        try {
            log.info("Getting list of dependency records linked to customer " + customerId);
            return dependencyService.getDependenciesForCustomer(customerId);
        } catch (Exception e) {
            log.error("Exception occurred while getting list of dependency records linked to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/linked-to-application", params = "applicationId")
    public List<Dependency> getDependenciesForApplication(@PathVariable @NotNull Long customerId, @RequestParam @NotNull Long applicationId) {
        try {
            log.info("Getting list of dependency records linked to customer " + customerId + " for application " + applicationId);
            return dependencyService.getDependenciesForApplication(customerId, applicationId);
        } catch (Exception e) {
            log.error("Exception occurred while getting list of dependency records linked to customer " + customerId + " for application " + applicationId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/{dependencyId}")
    public Dependency getDependencyById(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long dependencyId) {
        try {
            log.info("Getting dependency details linked to customer " + customerId + " for dependency " + dependencyId);
            return dependencyService.getDependencyById(customerId, dependencyId);
        } catch (Exception e) {
            log.error("Exception occurred while getting dependency details linked to customer " + customerId + " for dependency " + dependencyId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/unlinked-to-application", params = "applicationId")
    public List<Dependency> getUnlinkedDependenciesForApplication(@PathVariable @NotNull Long customerId, @RequestParam @NotNull Long applicationId) {
        try {
            log.info("Getting list of dependency records unlinked to application " + applicationId + " for customer " + customerId);
            return dependencyService.getUnlinkedDependenciesForApplication(customerId, applicationId);
        } catch (Exception e) {
            log.error("Exception occurred while getting list of dependency records unlinked to application " + applicationId + " for customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @DeleteMapping(value = "/{dependencyId}")
    public ResponseEntity<Object> deleteDependency(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long dependencyId) {
        try {
            log.info("Deleting dependency " + dependencyId + " related to customer " + customerId);
            dependencyService.deleteDependency(customerId, dependencyId);
            return ResponseEntity.ok("{\"message\":\"Deleted dependency " + dependencyId + " details related to customerId " + customerId + "\"}");
        } catch (Exception e) {
            log.error("Exception occurred while deleting dependency " + dependencyId + " related to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
