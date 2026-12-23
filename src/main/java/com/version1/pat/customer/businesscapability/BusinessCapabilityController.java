package com.version1.pat.customer.businesscapability;

import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/api/customers/{customerId}/businesscapabilities")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class BusinessCapabilityController {

    @Autowired
    private BusinessCapabilityService businessCapabilityService;


    @GetMapping
    public List<BusinessCapability> getBusinessCapabilitiesForCustomer(@PathVariable @NotNull Long customerId) {
        try {
            log.info("getting list of business capabilities associate to customer " + customerId);
            return businessCapabilityService.getbusinesscapabilitiesforcustomer(customerId);
        } catch (Exception e) {
            log.error("Exception occurred while fetching list of business capabilities associate to customer " + customerId);
            throw new ApiException(e.getMessage());
        }
    }

    @GetMapping(value = "/{capabilityId}")
    public BusinessCapability getBusinessCapabilityById(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long capabilityId) {
        try {
            log.info("getting capabilities details for business capability " + capabilityId +" associated to customer " + customerId);
            return businessCapabilityService.getBusinessCapabilityById(customerId, capabilityId);
        } catch (Exception e) {
            log.error("Exception occurred while getting capabilities details for business capability " + capabilityId +" associated to customer " + customerId);
            throw new ApiException(e.getMessage());
        }
    }

    @GetMapping(value = "/{capabilityId}/subcapabilities")
    public List<SubCapability> getSubCapabilitiesForBusiness(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long capabilityId) {
        try {
            log.info("getting list of sub capabilities associate to business capability " + capabilityId + " for customer " + customerId);
            return businessCapabilityService.getSubCapabilitiesForBusiness(capabilityId);
        } catch (Exception e) {
            log.error("Exception occurred while fetching list of business capabilities associate to business capability " + capabilityId + " for customer " + customerId);
            throw new ApiException(e.getMessage());
        }
    }

    @GetMapping(value = "/{capabilityId}/subcapabilities/{subCapabilityId}")
    public SubCapability getSubCapabilityById(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long capabilityId, @PathVariable @NotNull Long subCapabilityId) {
        try {
            log.info("getting sub capability " + subCapabilityId + " details associate to business capability " + capabilityId + " for customer " + customerId);
            return businessCapabilityService.getSubCapabilityById(capabilityId, subCapabilityId);
        } catch (Exception e) {
            log.error("Exception occurred while fetching sub capability " + subCapabilityId + " details associate to business capability " + capabilityId + " for customer " + customerId);
            throw new ApiException(e.getMessage());
        }
    }

    @GetMapping(value = "/{capabilityId}/subcapabilities/linked-to-application", params = "applicationId")
    public List<SubCapability> getSubCapabilitiesForApplication(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long capabilityId, @RequestParam @NotNull Long applicationId) {
        try {
            log.info("getting list of sub capabilities associate to application " + applicationId + " for business capability " + capabilityId);
            return businessCapabilityService.getSubCapabilitiesForApplication(capabilityId, applicationId);
        } catch (Exception e) {
            log.error("Exception occurred while fetching list of business capabilities associate to application " + applicationId + " for business capability " + capabilityId);
            throw new ApiException(e.getMessage());
        }
    }

    @GetMapping(value = "/{capabilityId}/subcapabilities/unlinked-to-application", params = "applicationId")
    public List<SubCapability> getUnlinkedSubCapabilitiesForApplication(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long capabilityId, @RequestParam @NotNull Long applicationId) {
        try {
            log.info("getting list of sub capabilities unlinked with application " + applicationId + " for business capability " + capabilityId);
            return businessCapabilityService.getUnlinkedSubCapabilitiesForApplication(capabilityId, applicationId);
        } catch (Exception e) {
            log.error("Exception occurred while fetching list of business capabilities unlinked with application " + applicationId + " for business capability " + capabilityId);
            throw new ApiException(e.getMessage());
        }
    }

    @PostMapping
    public ResponseEntity<Object> saveBusinessCapabilities(@PathVariable @NotNull Long customerId, @RequestBody @NotNull List<CapabilityDto> businessCapabilities) {
        try {
            log.info("Saving list of business capabilities associate to customer " + customerId);
            businessCapabilityService.saveBusinessCapabilities(customerId, businessCapabilities);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.info("Exception occurred while saving list of business capabilities associate to customer " + customerId);
            throw new ApiException(e.getMessage());
        }
    }

    @PostMapping(value = "/{capabilityId}/subcapabilities")
    public ResponseEntity<Object> saveSubCapabilities(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long capabilityId, @RequestBody @NotNull List<CapabilityDto> subCapabilities) {
        try {
            log.info("Saving list of sub capabilities associate to business capability " + capabilityId + " for customer " + customerId);
            businessCapabilityService.saveSubCapabilities(customerId, capabilityId, subCapabilities);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.info("Exception occurred while saving list of sub capabilities associate to business capability " + capabilityId + " for customer " + customerId);
            throw new ApiException(e.getMessage());
        }
    }

    @PostMapping("/{capabilityId}/upload")
    public ResponseEntity<Object> uploadBusinessCapabilityDocument(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long capabilityId, @RequestParam(value = "file") @NotNull MultipartFile file) {
        try {
            log.info("Business capability offline template upload process initiated for customer " + customerId + " for business capability " + capabilityId);
            businessCapabilityService.uploadBusinessCapabilityDocument(file, customerId, capabilityId);
            return new ResponseEntity<Object>("Business capability offline template document upload is successful", HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Exception occurred while uploading business capability offline template document related to customer " + customerId + " for business capability " + capabilityId,
                    e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @DeleteMapping
    public ResponseEntity<Object> deleteBusinessCapabilities(@PathVariable @NotNull Long customerId, @RequestBody @NotNull List<Long> idList) {
        try {
            log.info("Deleting list of business capabilities " +  idList + " associated to customer " + customerId);
            businessCapabilityService.deleteBusinessCapabilities(customerId, idList);
            return new ResponseEntity<Object>("Successfully deleted business capabilities " + idList + " linked to customer " + customerId, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception occurred while deleting list of business capabilities " +  idList + " associated to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @DeleteMapping(value = "/{capabilityId}/subcapabilities")
    public ResponseEntity<Object> deleteSubCapabilities(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long capabilityId, @RequestBody @NotNull List<Long> idList) {
        try {
            log.info("Deleting list of sub capabilities " +  idList + " linked with business capability " + capabilityId + " associated to customer " + customerId);
            businessCapabilityService.deleteSubCapabilities(customerId, capabilityId, idList);
            return new ResponseEntity<Object>("Successfully deleted sub capabilities " + idList + " linked with business capability " + capabilityId + " associated to customer " + customerId, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception occurred while deleting list of sub capabilities " +  idList + " linked with business capability " + capabilityId + " associated to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/summary")
    public CapabilitiesSummaryDto getCapabilitiesSummaryForCustomer(@PathVariable @NotNull Long customerId) {
        try {
            log.info("Fetching List of capability summary associated with customer " + customerId);
            return businessCapabilityService.getCapabilitiesSummaryForCustomer(customerId);
        } catch (Exception e) {
            log.error("Failed to fetch List of capability summary associated with customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
