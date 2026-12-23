package com.version1.pat.customer.portfolio.datacentre;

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
@RequestMapping("/api/customers/{customerId}/datacentres")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class DataCentreController {

    @Autowired
    private DataCentreService dataCentreService;

    @GetMapping
    public List<DataCentre> getDataCentres(@PathVariable @NotNull Long customerId) {
        try {
            log.info(
                    "Getting list of data centers associated with customerId  " + customerId);
            return dataCentreService.getDataCentres(customerId);
        } catch (Exception e) {
            log.error("Failed to get list of data centres associated with customerId "
                    + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping("/{dataCentreId}")
    public DataCentre getDataCentreById(@PathVariable @NotNull Long dataCentreId, @PathVariable @NotNull Long customerId) {
        try {
            log.info(
                    "Fetching data center details associated with customerId  " + customerId);
            return dataCentreService.getDataCentreById(dataCentreId, customerId);
        } catch (Exception e) {
            log.error("Failed to fetch data centre details associated with customerId "
                    + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @PostMapping
    public ResponseEntity<Object> saveDataCentres(@PathVariable @NotNull Long customerId, @RequestBody @NotNull List<DataCentreDto> dataCentreDtos) {
        try {
            log.info(
                    "Saving list of data center details with customerId  " + customerId);
            dataCentreService.saveDataCentres(customerId, dataCentreDtos);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.error("Exception occurred while saving data centre details with customerId "
                    + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @DeleteMapping("/{dataCentreId}")
    public ResponseEntity<Object> deleteDataCenter(@PathVariable @NotNull Long dataCentreId, @PathVariable @NotNull Long customerId) {
        try {
            log.info(
                    "Deleting data center " + dataCentreId + " details associated with customerId  " + customerId);
            dataCentreService.deleteDataCenter(dataCentreId, customerId);
            return ResponseEntity.ok("{\"message\":\"Deleted data centre " + dataCentreId + " details related to customerId " + customerId + "\"}");
        } catch (Exception e) {
            log.error("Exception occurred while deleting data centre " + dataCentreId + " details associated with customerId "
                    + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
