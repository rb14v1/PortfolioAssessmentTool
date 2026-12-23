package com.version1.pat.customer.portfolio.rules;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentRepository;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompId;
import com.version1.pat.lookups.products.MatchedProduct;
import com.version1.pat.lookups.products.ProductsService;
import com.version1.pat.util.AuthUtilsTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static com.version1.pat.lookups.products.ProductTest.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ComponentRulesTest {

    @Mock
    private ComponentRepository componentRepository;

    @Mock
    private ProductsService productsService;

    @InjectMocks
    private ComponentRules componentRules;

    @Test
    void testRule_DatabaseRules() {

        Set<Component> components = new HashSet<>();

        Component componentWithNameAndVersion = new Component();
        componentWithNameAndVersion.setAuditInfo(new AuditInfo());
        componentWithNameAndVersion.setId(1L);
        componentWithNameAndVersion.setIsvName("Oracle");
        componentWithNameAndVersion.setVersion("12.1");

        Component componentWithNoNameOrVersion = new Component();
        componentWithNoNameOrVersion.setAuditInfo(new AuditInfo());
        componentWithNoNameOrVersion.setId(1L);

        Component componentWithNameButNoVersion = new Component();
        componentWithNameButNoVersion.setAuditInfo(new AuditInfo());
        componentWithNameButNoVersion.setId(3L);
        componentWithNameButNoVersion.setIsvName("Oracle");

        MatchedProduct outOfSupportDB = MatchedProduct.builder().version(outOfSupportVersion()).build();
        MatchedProduct inSupportDB = MatchedProduct.builder().version(inSupportVersion()).build();
        MatchedProduct extendedSupportDB = MatchedProduct.builder().version(extendedSupportVersion()).build();
        MatchedProduct dbWithoutVersion = MatchedProduct.builder().build();

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setComponents(components);

        AuthUtilsTest.setupMock();

        customer.setComponents(new HashSet<>(Arrays.asList(componentWithNameAndVersion)));
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(inSupportDB));
        componentRules.apply(customer, Optional.empty());
        verify(componentRepository, times(1)).saveAll(anyList());
        assertEquals("Green", componentWithNameAndVersion.getHealthRAGDerived());
        assertEquals("Mainstream", componentWithNameAndVersion.getSupportStatusDerived());
        assertEquals(inSupportDB.getVersion().getEndOfSupportDate(), componentWithNameAndVersion.getEndOfSupportDate());

        reset(productsService, componentRepository);
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(extendedSupportDB));
        componentRules.apply(customer, Optional.empty());
        verify(componentRepository, times(1)).saveAll(anyList());
        assertEquals("Amber", componentWithNameAndVersion.getHealthRAGDerived());
        assertEquals("Extended", componentWithNameAndVersion.getSupportStatusDerived());
        assertEquals(extendedSupportDB.getVersion().getEndOfSupportDate(), componentWithNameAndVersion.getEndOfSupportDate());

        reset(productsService, componentRepository);
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(outOfSupportDB));
        componentRules.apply(customer, Optional.empty());
        verify(componentRepository, times(1)).saveAll(anyList());
        assertEquals("Red", componentWithNameAndVersion.getHealthRAGDerived());
        assertEquals("Out Of Support", componentWithNameAndVersion.getSupportStatusDerived());
        assertEquals(outOfSupportDB.getVersion().getEndOfSupportDate(), componentWithNameAndVersion.getEndOfSupportDate());

        customer.setComponents(new HashSet<>(Arrays.asList(componentWithNameButNoVersion)));
        reset(productsService, componentRepository);
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(dbWithoutVersion));
        componentRules.apply(customer, Optional.empty());
        verify(componentRepository, times(1)).saveAll(anyList());
        assertNull(componentWithNameButNoVersion.getHealthRAGDerived());
        assertNull(componentWithNameButNoVersion.getSupportStatusDerived());
        assertNull(componentWithNameButNoVersion.getEndOfSupportDate());

        customer.setComponents(new HashSet<>(Arrays.asList(componentWithNoNameOrVersion)));
        reset(productsService, componentRepository);
        componentRules.apply(customer, Optional.empty());
        verify(componentRepository, times(1)).saveAll(anyList());
        assertNull(componentWithNoNameOrVersion.getHealthRAGDerived());
        assertNull(componentWithNoNameOrVersion.getSupportStatusDerived());
        assertNull(componentWithNoNameOrVersion.getEndOfSupportDate());
    }

    @Test
    void testMigrationPatternDerivedRule() {
        Component component = new Component();
        component.setId(1L);
        component.setComponentName("Comp 1");

        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setId(1L);
        infrastructure.setName("Infra 1");
        infrastructure.setCloudReadiness("Ready");
        infrastructure.setMigrationPatternDerived("Rehost");

        Infrastructure infrastructure1 = new Infrastructure();
        infrastructure1.setId(2L);
        infrastructure1.setName("Infra 2");
        infrastructure1.setCloudReadiness("Not Ready");
        infrastructure1.setMigrationPatternDerived("Unknown");

        InfraComp infraComp = new InfraComp();
        infraComp.setComponent(component);
        infraComp.setInfrastructure(infrastructure);
        infraComp.setId(new InfraCompId(component.getId(), infrastructure.getId()));

        InfraComp infraComp1 = new InfraComp();
        infraComp1.setComponent(component);
        infraComp1.setInfrastructure(infrastructure1);
        infraComp1.setId(new InfraCompId(component.getId(), infrastructure1.getId()));

        component.setInfrastructures(new HashSet<>(Arrays.asList(infraComp, infraComp1)));
        infrastructure.setComponents(new HashSet<>(Arrays.asList(infraComp, infraComp1)));

        componentRules.setMigrationPatternDerived(component);
        assertEquals(component.getMigrationPatternDerived(), MigrationPatternType.UNKNOWN.getType());

        infrastructure.setMigrationPatternDerived("Replatform");
        infrastructure1.setMigrationPatternDerived("Rehost");

        componentRules.setMigrationPatternDerived(component);
        assertEquals(component.getMigrationPatternDerived(), MigrationPatternType.REPLATFORM.getType());

        infrastructure.setMigrationPatternDerived("Replatform");
        infrastructure1.setMigrationPatternDerived(null);

        componentRules.setMigrationPatternDerived(component);
        assertEquals(component.getMigrationPatternDerived(), MigrationPatternType.UNKNOWN.getType());

        infrastructure.setMigrationPatternDerived(null);
        infrastructure1.setMigrationPatternDerived(null);

        componentRules.setMigrationPatternDerived(component);
        assertEquals(component.getMigrationPatternDerived(), MigrationPatternType.UNKNOWN.getType());
    }

    @Test
    void testHealthRAGDerivedRule() {
        Component component = new Component();
        component.setId(1l);
        component.setIsvName("Oracle");
        component.setVersion("12.1");
        List<InfraComp> infraComps = new ArrayList<>();

        Infrastructure infra = new Infrastructure();
        infra.setId(1L);
        infra.setHealthRAGDerived("Red");

        Infrastructure infra1 = new Infrastructure();
        infra1.setId(1L);
        infra1.setHealthRAGDerived("Green");

        InfraComp infraComp = new InfraComp();
        infraComp.setComponent(component);
        infraComp.setInfrastructure(infra);
        infraComp.setId(new InfraCompId(component.getId(), infra.getId()));
        infraComps.add(infraComp);

        InfraComp infraComp1 = new InfraComp();
        infraComp1.setComponent(component);
        infraComp1.setInfrastructure(infra1);
        infraComp1.setId(new InfraCompId(component.getId(), infra1.getId()));
        infraComps.add(infraComp1);

        component.setInfrastructures(new HashSet<>(infraComps));
        infra.setComponents(new HashSet<>(infraComps));
        infra1.setComponents(new HashSet<>(infraComps));
        componentRules.setHealthRAGDerivedRule(component, "Red");
        assertEquals("Red", component.getHealthRAGDerived());

        infra.setHealthRAGDerived("Amber");
        component.setIsvName("Test");
        component.setVersion("1.1");
        componentRules.setHealthRAGDerivedRule(component, null);
        assertEquals("Amber", component.getHealthRAGDerived());

        infra.setHealthRAGDerived("Amber");
        infra1.setHealthRAGDerived("Green");
        componentRules.setHealthRAGDerivedRule(component, "Red");
        assertEquals("Red", component.getHealthRAGDerived());

        component.setInfrastructures(null);
        componentRules.setHealthRAGDerivedRule(component, null);
        assertEquals("", component.getHealthRAGDerived());

    }

}
