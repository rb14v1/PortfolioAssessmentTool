package com.version1.pat.cache;

import com.version1.pat.features.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import javax.transaction.Transactional;
import java.util.List;
import java.util.Optional;

import static java.util.Optional.ofNullable;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
public class CacheServiceIntegrationTest {

    @Autowired
    private CacheService cacheService;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private PATFeatureService PATFeatureService;

    @Autowired
    private PATFeatureRepository PATFeatureRepository;

    private PATFeature feature = new PATFeature();

    @BeforeEach
    @Commit
    public void saveFeature() {
        feature.setName(Feature.CUSTOMER_AUTH_CHECK);
        feature.setIsEnabled(true);
        feature = PATFeatureRepository.save(feature);
        PATFeature patFeatureByName = PATFeatureService.getByFeatureName(feature.getName());
        List<PATFeature> patFeatures = PATFeatureService.getAllFeatures();
    }

    @Test
    public void testDeleteAllCache() {
        cacheService.deleteAllCaches();
        Optional<PATFeature> fullFeaturesList = getCachedFeatures(Feature.CUSTOMER_AUTH_CHECK, "fullFeaturesList");
        assertEquals(fullFeaturesList.isEmpty(), true);
        Optional<PATFeature> featureByNameDetails = getCachedFeatures(Feature.CUSTOMER_AUTH_CHECK, "featureByNameDetails");
        assertEquals(featureByNameDetails.isEmpty(), true);
    }

    @Test
    public void testDeleteCacheByName() {
        Optional<PATFeature> patFeature = getCachedFeatures(Feature.CUSTOMER_AUTH_CHECK, "featureByNameDetails");
        assertEquals(patFeature.isEmpty(), false);
        cacheService.deleteCacheByName("featureByNameDetails");
        Optional<PATFeature> optionalPATFeature = getCachedFeatures(Feature.CUSTOMER_AUTH_CHECK, "featureByNameDetails");
        assertEquals(optionalPATFeature.isEmpty(), true);
    }

    private Optional<PATFeature> getCachedFeatures(Feature name, String cacheName) {
        return ofNullable(cacheManager.getCache(cacheName)).map(c -> c.get(name, PATFeature.class));
    }
}
