package com.version1.pat.customer.businesscapability;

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
@RequestMapping("/api/customers/{customerId}/businesscapabilities/{capabilityId}/subCapabilitiesToApplications")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class SubCapabilitiesToAppController {

    @Autowired
    private BusinessCapabilityService businessCapabilityService;

    @PatchMapping
    public ResponseEntity<Object> linkSubCapabilitiesToApplications(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long capabilityId, @RequestBody @NotNull List<SubCapabilitiesToAppLinkingDto> subCapabilitiesToAppLinkingDtoList) {
        try {
            log.info("Linking list of subCapabilities to applications that are associated with customer " + customerId + " for business " + capabilityId);
            businessCapabilityService.linkSubCapabilitiesToApplications(customerId, capabilityId, subCapabilitiesToAppLinkingDtoList);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.info("Exception occurred while linking list of subCapabilities to applications that are associated with customer " + customerId + " for business " + capabilityId);
            throw new ApiException(e.getLocalizedMessage());
        }

    }


}
