package com.version1.pat.carboncalculator.carbonfootprint;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/carbonfootprint")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class CarbonFootprintController {


    @Autowired
    private CarbonFootprintService carbonFootprintService;

    @GetMapping("/{customerId}")
    public String getCarbonFootprintForCustomer(@PathVariable @NotNull Long customerId) {
        try {
            log.info("Fetching List of CarbonFootprint records for customer {}", customerId);
            return carbonFootprintService.getCarbonFootprintForCustomer(customerId);
        } catch (Exception e) {
            log.error("Failed to fetch List of carbon details present... ", e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping("/{customerId}/summary")
    public ResponseEntity<Map<String,String>> getCarbonFootprintSummaryForCustomer(@PathVariable @NotNull Long customerId) {
        try {
            log.info("Fetching summary of calculated carbon footprints for customer {}", customerId);
            return new ResponseEntity<>(carbonFootprintService.getCarbonFootprintSummaryForCustomer(customerId), HttpStatus.OK);
        } catch (Exception e) {
            log.error("Failed to fetch summary of calculated carbon footprints for customer {}" + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping("/{customerId}/refresh")
    public List<CarbonFootprint> refreshEmptyInfraCarbonData(@PathVariable @NotNull Long customerId) {
        try {
            log.info("Fetching List of CarbonFootprint records which have been refreshed for customer {}",
                customerId);
            return carbonFootprintService.refreshEmptyInfraCarbonData(customerId);
        } catch (Exception e) {
            log.error("Failed to fetch List of carbon details present... ", e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping("/{customerId}/infrastructure")
    public List<CarbonFootprint> findByInfrastructure(@PathVariable @NotNull Long customerId,
                                                      @RequestParam @NotNull String infrastructureId) {
        try {
            log.info("Fetching List of carbon details present for customer label... ");
            return carbonFootprintService.findByInfrastructureId(customerId, infrastructureId);
        } catch (Exception e) {
            log.error("Failed to fetch List of carbon details present for label... ", e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping("/{customerId}/infrastructure_year")
    public CarbonFootprint findByInfrastructureAndYear(@PathVariable @NotNull Long customerId,
                                                       @RequestParam @NotNull String infrastructureId,
                                                       @RequestParam @NotNull Integer year) {
        try {
            log.info("Fetching List of carbon details present for label and year... ");
            return carbonFootprintService.findByInfrastructureIdAndYear(customerId, year, infrastructureId);
        } catch (Exception e) {
            log.error("Failed to fetch List of carbon details present for label and year ", e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
