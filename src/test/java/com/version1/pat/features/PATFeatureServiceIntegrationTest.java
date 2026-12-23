package com.version1.pat.features;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import javax.transaction.Transactional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
public class PATFeatureServiceIntegrationTest {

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
    }

    @Test
    public void test_getAllFeatures() {
        List<PATFeature> features = PATFeatureService.getAllFeatures();
        assertEquals(features.isEmpty(), false);
    }

    @Test
    public void test_getFeaturesByName() {
        PATFeature patFeature = PATFeatureService.getByFeatureName(feature.getName());
        assertNotNull(patFeature);
        assertEquals(patFeature.getIsEnabled(), true);
        assertEquals(patFeature.getName().getFeatureName(), feature.getName().getFeatureName());
    }
}
