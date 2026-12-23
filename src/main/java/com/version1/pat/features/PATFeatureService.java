package com.version1.pat.features;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class PATFeatureService {

    @Autowired
    private PATFeatureRepository PATFeatureRepository;

    @Cacheable("fullFeaturesList")
    public List<PATFeature> getAllFeatures() {
        log.info("Entered into getAllFeatures() service class method to fetch list of pat features information");
        return (List<PATFeature>) PATFeatureRepository.findAll();
    }

    @Cacheable("featureByNameDetails")
    public PATFeature getByFeatureName(Feature featureName) {
        log.info("Entered into getByFeatureName() service class method to fetch pat feature " + featureName + " information");
        return PATFeatureRepository.findByName(featureName);
    }

    @Cacheable("isFeatureEnabled")
    public Boolean isEnabled(Feature featureName) {
        log.info("Entered into isEnabled() service class method to fetch pat isEnabled value for feature " + featureName );
        return PATFeatureRepository.findByName(featureName).getIsEnabled();
    }
}
