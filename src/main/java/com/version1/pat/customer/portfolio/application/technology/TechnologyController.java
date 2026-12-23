package com.version1.pat.customer.portfolio.application.technology;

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
@RequestMapping("/api/customers/{customerId}/technologies")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class TechnologyController {

    @Autowired
    private TechnologyService technologyService;

    @GetMapping(value = "/linked-to-application", params = "applicationId")
    public ResponseEntity<List<Technology>> getTechnologiesForApplication(@PathVariable @NotNull Long customerId,
                                                                          @RequestParam @NotNull Long applicationId) {
        try {
            log.info("Getting list of technology records associated with application " + applicationId);
            return ResponseEntity.ok(technologyService.getTechnologiesForApplication(customerId, applicationId));
        } catch (Exception e) {
            log.error("Exception occurred while getting list of technology records associated with application " + applicationId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @PostMapping
    public ResponseEntity<Object> saveTechnologies(@PathVariable @NotNull Long customerId, @RequestBody @NotNull List<TechnologyDto> dtos) {
        try {
            log.info("Saving list of technology records under customer " + customerId);
            technologyService.saveTechnologies(customerId, dtos);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.error("Exception occurred while saving list of technology records under customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
