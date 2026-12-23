package com.version1.pat.customer.portfolio.rules;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import com.version1.pat.lookups.products.MatchedProduct;
import com.version1.pat.lookups.products.ProductsService;
import com.version1.pat.util.AuthUtilsTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static com.version1.pat.lookups.products.ProductTest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InfrastructureRulesTest {

    @Mock
    InfrastructureRepository infrastructureRepository;

    @Mock
    private ProductsService productsService;

    @InjectMocks
    InfrastructureRules infrastructureRules;

    @Test
    void testRule_OSRules() {

        Set<Infrastructure> infrastructureSet = new HashSet<>();

        Infrastructure infraWithOSAndVersion = new Infrastructure();
        infraWithOSAndVersion.setId(1L);
        infraWithOSAndVersion.setCloudReadiness(null);
        infraWithOSAndVersion.setAuditInfo(new AuditInfo());
        infraWithOSAndVersion.setDescription("Testing cloud readiness rule where cloud readiness is based on OS");
        infraWithOSAndVersion.setOperatingSystem("Red Hat Enterprise Linux");
        infraWithOSAndVersion.setOperatingSystemVersion("7.1");

        Infrastructure infraWithNoOSOrVersion = new Infrastructure();
        infraWithNoOSOrVersion.setId(2L);
        infraWithNoOSOrVersion.setAuditInfo(new AuditInfo());
        infraWithNoOSOrVersion.setDescription("Testing cloud readiness rule where no OS is set");

        Infrastructure infraWithOSButNoVersion = new Infrastructure();
        infraWithOSButNoVersion.setId(3L);
        infraWithOSButNoVersion.setCloudReadiness(null);
        infraWithOSButNoVersion.setAuditInfo(new AuditInfo());
        infraWithOSButNoVersion.setDescription("Testing that OS rules are not applied when no version is present");
        infraWithOSButNoVersion.setOperatingSystem("Red Hat Enterprise Linux");
        infraWithOSButNoVersion.setOperatingSystemVersion(null);

        MatchedProduct outOfSupportOS = MatchedProduct.builder().version(outOfSupportVersion()).build();
        MatchedProduct inSupportOS = MatchedProduct.builder().version(inSupportVersion()).build();
        MatchedProduct extendedSupportOS = MatchedProduct.builder().version(extendedSupportVersion()).build();
        MatchedProduct osWithoutVersion = MatchedProduct.builder().build();

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setInfrastructures(infrastructureSet);

        AuthUtilsTest.setupMock();

        customer.setInfrastructures(new HashSet<>(Arrays.asList(infraWithOSAndVersion)));
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(inSupportOS));
        infrastructureRules.apply(customer, Optional.empty());
        verify(infrastructureRepository, times(1)).saveAll(anyList());
        assertEquals("Green", infraWithOSAndVersion.getHealthRAGDerived());
        assertEquals("Mainstream", infraWithOSAndVersion.getSupportStatus());
        assertEquals(inSupportOS.getVersion().getEndOfSupportDate(), infraWithOSAndVersion.getEndOfSupportDate());

        reset(productsService, infrastructureRepository);
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(extendedSupportOS));
        infrastructureRules.apply(customer, Optional.empty());
        verify(infrastructureRepository, times(1)).saveAll(anyList());
        assertEquals("Amber", infraWithOSAndVersion.getHealthRAGDerived());
        assertEquals("Extended", infraWithOSAndVersion.getSupportStatus());
        assertEquals(extendedSupportOS.getVersion().getEndOfSupportDate(), infraWithOSAndVersion.getEndOfSupportDate());

        reset(productsService, infrastructureRepository);
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(outOfSupportOS));
        infrastructureRules.apply(customer, Optional.empty());
        verify(infrastructureRepository, times(1)).saveAll(anyList());
        assertEquals("Red", infraWithOSAndVersion.getHealthRAGDerived());
        assertEquals("Out Of Support", infraWithOSAndVersion.getSupportStatus());
        assertEquals(outOfSupportOS.getVersion().getEndOfSupportDate(), infraWithOSAndVersion.getEndOfSupportDate());

        customer.setInfrastructures(new HashSet<>(Arrays.asList(infraWithOSButNoVersion)));
        reset(productsService, infrastructureRepository);
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(osWithoutVersion));
        infrastructureRules.apply(customer, Optional.empty());
        verify(infrastructureRepository, times(1)).saveAll(anyList());
        assertNull(infraWithOSButNoVersion.getHealthRAGDerived());
        assertNull(infraWithOSButNoVersion.getSupportStatus());
        assertNull(infraWithOSButNoVersion.getEndOfSupportDate());

        customer.setInfrastructures(new HashSet<>(Arrays.asList(infraWithNoOSOrVersion)));
        reset(productsService, infrastructureRepository);
        infrastructureRules.apply(customer, Optional.empty());
        verify(infrastructureRepository, times(1)).saveAll(anyList());
        assertNull(infraWithNoOSOrVersion.getHealthRAGDerived());
        assertNull(infraWithNoOSOrVersion.getSupportStatus());
        assertNull(infraWithNoOSOrVersion.getEndOfSupportDate());
    }

    @Test
    void testMigrationPatternDerivedRule() {
        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setName("Infra 1");
        infrastructure.setId(1L);
        infrastructure.setCloudReadiness("ready");

        infrastructureRules.setMigrationPatternDerived(infrastructure);
        assertEquals(infrastructure.getMigrationPatternDerived(), "Rehost");

        infrastructure.setCloudReadiness("Ready With Conditions");

        infrastructureRules.setMigrationPatternDerived(infrastructure);
        assertEquals(infrastructure.getMigrationPatternDerived(), "Replatform");

        infrastructure.setCloudReadiness("test");

        infrastructureRules.setMigrationPatternDerived(infrastructure);
        assertEquals(infrastructure.getMigrationPatternDerived(), "Unknown");

        infrastructure.setCloudReadiness(null);

        infrastructureRules.setMigrationPatternDerived(infrastructure);
        assertEquals(infrastructure.getMigrationPatternDerived(), "Unknown");
    }

}
