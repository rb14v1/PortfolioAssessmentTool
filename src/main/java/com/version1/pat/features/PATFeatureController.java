package com.version1.pat.features;

import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/api/features")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class PATFeatureController {

    @Autowired
    private PATFeatureService PATFeatureService;

    @GetMapping
    public List<PATFeature> getAllFeatures() {
        try {
            log.info("Getting list of all pat features information");
            return PATFeatureService.getAllFeatures();
        } catch (Exception e) {
            log.error("Exception occurred while fetching all pat features list" + e.getLocalizedMessage());
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping("/{featureName}")
    public PATFeature getByFeatureName(@PathVariable @NotNull Feature featureName) {
        try {
            log.info("Getting feature " + featureName + " details");
            return PATFeatureService.getByFeatureName(featureName);
        } catch (Exception e) {
            log.error("Exception occurred while fetching feature " + featureName + " details" + e.getLocalizedMessage());
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
