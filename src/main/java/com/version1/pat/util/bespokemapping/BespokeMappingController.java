package com.version1.pat.util.bespokemapping;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.user.authorization.ExcludeFromAuthorisationCheck;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;


@RestController
@RequestMapping("/api/bespoke/schema")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class BespokeMappingController {

    @Autowired
    private BespokeMappingService bespokeMappingService;

    @GetMapping
    @ExcludeFromAuthorisationCheck
    public ResponseEntity<Object> getBespokeMappingSchema() {
        try {
            log.info("Fetching schema details used by bespoke mapping function ");
            return ResponseEntity.ok(bespokeMappingService.getBespokeMappingSchema());
        } catch (Exception e) {
            log.error("Failed to fetch schema details used by bespoke mapping function ", e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
