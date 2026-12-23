package com.version1.pat.customer.portfolio.rules;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.config.CustomerConfig;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.application.technology.Technology;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompId;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.reset;

@ExtendWith(MockitoExtension.class)
class ApplicationRulesTest {

    @Mock
    ApplicationRepository applicationRepository;

    @InjectMocks
    ApplicationRules applicationRules;

    @Mock
    ProductsService productsService;

    @Mock
    RulesService rulesService;

    @Test
    public void testApplicationRules() {
        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setName("Infra Test");
        infrastructure.setAuditInfo(new AuditInfo());
        Set<Infrastructure> infrastructureSet = new HashSet<>();
        infrastructureSet.add(infrastructure);

        Component component = new Component();
        component.setComponentName("Component Test");
        component.setComponentType("Comp Type");
        component.setAuditInfo(new AuditInfo());
        Set<Component> componentSet = new HashSet<>();
        componentSet.add(component);

        Application app = new Application();
        app.setName("Test App");
        app.setId(1L);
        app.setUserCount(50);
        app.setVmRankingDerived("2");
        app.setBusinessCriticality("Test Business Criticality");
        app.setPublicFacing(true);
        app.setDataClassification("Test Data Classification");
        app.setInterfaceRankingDerived("Test Interface Ranking");
        app.setPublicFacing(true);
        app.setInterfaceRankingDerived("Interface");
        app.setAuditInfo(new AuditInfo());
        Set<Application> appSet = new HashSet<>();
        appSet.add(app);

        AppInfra applicationInfrastructure = new AppInfra();
        applicationInfrastructure.setInfrastructure(infrastructure);
        applicationInfrastructure.setApplication(app);
        Set<AppInfra> applicationInfrastructureSet = new HashSet<>(Arrays.asList(applicationInfrastructure));
        app.setInfrastructures(applicationInfrastructureSet);

        AppComp appComp = new AppComp();
        appComp.setApplication(app);
        appComp.setComponent(component);
        appComp.setId(new AppCompId(app.getId(), component.getId()));
        Set<AppComp> appCompSet = new HashSet<>(Arrays.asList(appComp));
        app.setComponents(appCompSet);

        Set<CustomerConfig> CustomerConfigSet = new HashSet<>();
        CustomerConfig CustomerConfig = new CustomerConfig();
        CustomerConfig.setType("no_of_users_rating");
        CustomerConfig.setMin(25);
        CustomerConfig.setLabel("Test Label");
        CustomerConfigSet.add(CustomerConfig);

        CustomerConfig CustomerConfig2 = new CustomerConfig();
        CustomerConfig2.setType("vm_count_rating");
        CustomerConfig2.setMin(1);
        CustomerConfig2.setLabel("vm Count");
        CustomerConfigSet.add(CustomerConfig2);

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setApplications(appSet);
        customer.setCustomerConfigs(CustomerConfigSet);

        AuthUtilsTest.setupMock();

        applicationRules.apply(customer, Optional.empty());

        verify(applicationRepository, times(1)).
                saveAll(anyList());
    }

    @Test
    public void testUserRanking() {

        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setName("Infra Test");
        infrastructure.setAuditInfo(new AuditInfo());
        Set<Infrastructure> infrastructureSet = new HashSet<>();
        infrastructureSet.add(infrastructure);

        Component component = new Component();
        component.setComponentName("Comp Test");
        component.setComponentType("Comp Test");
        component.setAuditInfo(new AuditInfo());
        Set<Component> componentSet = new HashSet<>();
        componentSet.add(component);

        Application app1 = new Application();
        app1.setVmRankingDerived("High");
        app1.setUserCount(10);
        app1.setAuditInfo(new AuditInfo());
        Set<Application> appSet = new HashSet<>();
        appSet.add(app1);

        AppInfra applicationInfrastructure = new AppInfra();
        applicationInfrastructure.setInfrastructure(infrastructure);
        applicationInfrastructure.setApplication(app1);
        Set<AppInfra> applicationInfrastructureSet = new HashSet<>(Arrays.asList(applicationInfrastructure));
        app1.setInfrastructures(applicationInfrastructureSet);

        AppComp appComp = new AppComp();
        appComp.setApplication(app1);
        appComp.setComponent(component);
        appComp.setId(new AppCompId(app1.getId(), component.getId()));
        Set<AppComp> appCompSet = new HashSet<>(Arrays.asList(appComp));
        app1.setComponents(appCompSet);

        Set<CustomerConfig> CustomerConfigSet = new HashSet<>();
        CustomerConfig dc1 = new CustomerConfig();
        dc1.setType("no_of_users_rating");
        dc1.setMin(10);
        dc1.setLabel("Medium (10-50)");
        CustomerConfigSet.add(dc1);

        CustomerConfig dc2 = new CustomerConfig();
        dc2.setType("vm_count_rating");
        dc2.setMin(1);
        dc2.setLabel("High");
        dc2.setRating((short)10);
        CustomerConfigSet.add(dc2);

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setApplications(appSet);
        customer.setCustomerConfigs(CustomerConfigSet);

        AuthUtilsTest.setupMock();

        applicationRules.apply(customer, Optional.empty());

        assertEquals("Medium (10-50)", app1.getUserRankingDerived());
    }

    @Test
    public void testVmRanking() {

        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setName("Infra Test");
        infrastructure.setAuditInfo(new AuditInfo());
        Set<Infrastructure> infrastructureSet = new HashSet<>();
        infrastructureSet.add(infrastructure);

        Component component = new Component();
        component.setComponentName("Comp Test");
        component.setComponentType("Comp Test");
        component.setAuditInfo(new AuditInfo());
        Set<Component> componentSet = new HashSet<>();
        componentSet.add(component);

        Application app1 = new Application();
        app1.setVmRankingDerived("High");
        app1.setUserCount(10);
        app1.setAuditInfo(new AuditInfo());
        Set<Application> appSet = new HashSet<>();
        appSet.add(app1);

        AppInfra applicationInfrastructure = new AppInfra();
        applicationInfrastructure.setInfrastructure(infrastructure);
        applicationInfrastructure.setApplication(app1);
        Set<AppInfra> applicationInfrastructureSet = new HashSet<>(Arrays.asList(applicationInfrastructure));
        app1.setInfrastructures(applicationInfrastructureSet);

        AppComp appComp = new AppComp();
        appComp.setApplication(app1);
        appComp.setComponent(component);
        appComp.setId(new AppCompId(app1.getId(), component.getId()));
        Set<AppComp> appCompSet = new HashSet<>(Arrays.asList(appComp));
        app1.setComponents(appCompSet);

        Set<CustomerConfig> CustomerConfigSet = new HashSet<>();
        CustomerConfig dc1 = new CustomerConfig();
        dc1.setType("no_of_users_rating");
        dc1.setMin(10);
        dc1.setLabel("Medium (10-50)");
        CustomerConfigSet.add(dc1);

        CustomerConfig dc2 = new CustomerConfig();
        dc2.setType("vm_count_rating");
        dc2.setMin(1);
        dc2.setLabel("High");
        dc2.setRating((short)10);
        CustomerConfigSet.add(dc2);

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setApplications(appSet);
        customer.setCustomerConfigs(CustomerConfigSet);

        AuthUtilsTest.setupMock();

        applicationRules.apply(customer, Optional.empty());

        assertEquals("High", app1.getVmRankingDerived());
    }

    @Test
    public void testBusinessBenefit() {

        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setName("Infra Test");
        infrastructure.setAuditInfo(new AuditInfo());
        Set<Infrastructure> infrastructureSet = new HashSet<>();
        infrastructureSet.add(infrastructure);

        Component component = new Component();
        component.setComponentName("Comp Test");
        component.setComponentType("Comp Test");
        component.setAuditInfo(new AuditInfo());
        Set<Component> componentSet = new HashSet<>();
        componentSet.add(component);

        Application app1 = new Application();
        app1.setVmRankingDerived("High");
        app1.setMigrationPattern("Rehost");
        app1.setUserCount(10);
        app1.setAuditInfo(new AuditInfo());
        Set<Application> appSet = new HashSet<>();
        appSet.add(app1);

        AppInfra applicationInfrastructure = new AppInfra();
        applicationInfrastructure.setInfrastructure(infrastructure);
        applicationInfrastructure.setApplication(app1);
        Set<AppInfra> applicationInfrastructureSet = new HashSet<>(Arrays.asList(applicationInfrastructure));
        app1.setInfrastructures(applicationInfrastructureSet);

        AppComp appComp = new AppComp();
        appComp.setApplication(app1);
        appComp.setComponent(component);
        appComp.setId(new AppCompId(app1.getId(), component.getId()));
        Set<AppComp> appCompSet = new HashSet<>(Arrays.asList(appComp));
        app1.setComponents(appCompSet);

        Set<CustomerConfig> CustomerConfigSet = new HashSet<>();
        CustomerConfig dc1 = new CustomerConfig();
        dc1.setType("no_of_users_rating");
        dc1.setMin(10);
        dc1.setLabel("Test Label");
        CustomerConfigSet.add(dc1);

        CustomerConfig dc2 = new CustomerConfig();
        dc2.setType("vm_count_rating");
        dc2.setMin(1);
        dc2.setLabel("High");
        dc2.setRating((short)10);
        CustomerConfigSet.add(dc2);

        CustomerConfig dc3 = new CustomerConfig();
        dc3.setType("no_of_users_rating");
        dc3.setMin(25);
        dc3.setLabel("Test Label");
        CustomerConfigSet.add(dc3);

        CustomerConfig dc4 = new CustomerConfig();
        dc4.setType("migration_pattern_rating");
        dc4.setRating((short)20);
        dc4.setLabel("Rehost");
        CustomerConfigSet.add(dc4);

        CustomerConfig dc5 = new CustomerConfig();
        dc5.setType("Business_value");
        dc5.setRating((short)30);
        dc5.setLabel("High");
        CustomerConfigSet.add(dc5);

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setApplications(appSet);
        customer.setCustomerConfigs(CustomerConfigSet);

        AuthUtilsTest.setupMock();

        applicationRules.apply(customer, Optional.empty());

        assertEquals("High", app1.getBusinessBenefitDerived());
    }

    //Why are we asserting cloudReadiness with HealthRagDerived?
//    @Test
//    public void test_setCloudReadiness() {
//        assert_CloudReadinessRule("Red", new String[0]); //red when no servers associated
//        assert_CloudReadinessRule("Red", new String[1]); // red when no cloud readiness value set for associated server(s)
//        assert_CloudReadinessRule("Red", null, null); // same as above but applying where more than one server associated to app
//        assert_CloudReadinessRule("Red", null, "Green"); // Green only applies when all servers are green
//        assert_CloudReadinessRule("Green", "Green"); // All servers are green
//        assert_CloudReadinessRule("Green", "Green", "Green", "Green"); // All servers are green
//        assert_CloudReadinessRule("Amber", "Green", "Amber"); // Amber supersedes Green
//        assert_CloudReadinessRule("Red", "Red", "Green", "Amber"); // Red supersedes Amber
//
//    }
//
//    private void assert_CloudReadinessRule(String expected, String... infraCloudReadinessVals) {
//        Application app = new Application();
//        app.setName("Application");
//        app.setId(1l);
//
//        long infraId = 1l;
//        List<AppInfra> appInfras = new ArrayList<>();
//        for(String infraCloudReadiness : infraCloudReadinessVals) {
//            Infrastructure infra = new Infrastructure();
//            infra.setHealthRAGDerived(infraCloudReadiness);
//            infra.setId(infraId++);
//
//            AppInfra appInfra = new AppInfra();
//            appInfra.setInfrastructure(infra);
//            appInfra.setApplication(app);
//            AppInfraId appInfraId = new AppInfraId();
//            appInfraId.setApplicationId(app.getId());
//            appInfraId.setInfrastructureId(infra.getId());
//            appInfra.setId(appInfraId);
//
//            appInfras.add(appInfra);
//        }
//
//        app.setInfrastructures(new HashSet<>(appInfras));
//        applicationRules.setHealthRag(app);
//        assertEquals(expected, app.getHealthRAGDerived());
//    }

    @Test
    public void testDerivedEffort() {
        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setName("Infra Test");
        infrastructure.setAuditInfo(new AuditInfo());
        Set<Infrastructure> infrastructureSet = new HashSet<>();
        infrastructureSet.add(infrastructure);

        Component component = new Component();
        component.setComponentName("Comp Test");
        component.setComponentType("Comp Test");
        component.setAuditInfo(new AuditInfo());
        Set<Component> componentSet = new HashSet<>();
        componentSet.add(component);

        Application app1 = new Application();
        app1.setUserCount(40);
        app1.setPublicFacing(true);
        app1.setDataClassification("Sensitive Personal");
        app1.setBusinessCriticality("Platinum");
        app1.setMigrationPattern("Rehost");
        app1.setInterfaceRankingDerived("30");
        app1.setAuditInfo(new AuditInfo());
        Set<Application> appSet = new HashSet<>();
        appSet.add(app1);

        AppInfra applicationInfrastructure = new AppInfra();
        applicationInfrastructure.setInfrastructure(infrastructure);
        applicationInfrastructure.setApplication(app1);
        Set<AppInfra> applicationInfrastructureSet = new HashSet<>(Arrays.asList(applicationInfrastructure));
        app1.setInfrastructures(applicationInfrastructureSet);

        AppComp appComp = new AppComp();
        appComp.setApplication(app1);
        appComp.setComponent(component);
        appComp.setId(new AppCompId(app1.getId(), component.getId()));
        Set<AppComp> appCompSet = new HashSet<>(Arrays.asList(appComp));
        app1.setComponents(appCompSet);

        Set<CustomerConfig> CustomerConfigSet = new HashSet<>();
        CustomerConfig dc1 = new CustomerConfig();
        dc1.setType("no_of_users_rating");
        dc1.setMin(10);
        dc1.setLabel("Medium (10-50)");
        dc1.setRating((short) 10);
        CustomerConfigSet.add(dc1);

        CustomerConfig dc2 = new CustomerConfig();
        dc2.setType("vm_count_rating");
        dc2.setMin(1);
        dc2.setLabel("High");
        dc2.setRating((short) 10);
        CustomerConfigSet.add(dc2);

        CustomerConfig dc3 = new CustomerConfig();
        dc3.setType("no_of_users_rating");
        dc3.setMin(50);
        dc3.setLabel("High (50-100)");
        CustomerConfigSet.add(dc3);

        CustomerConfig dc4 = new CustomerConfig();
        dc4.setType("migration_pattern_rating");
        dc4.setRating((short) 20);
        dc4.setLabel("Rehost");
        CustomerConfigSet.add(dc4);

        CustomerConfig dc5 = new CustomerConfig();
        dc5.setType("migration_pattern_rating");
        dc5.setRating((short) 0);
        dc5.setLabel("Replace");
        CustomerConfigSet.add(dc5);

        CustomerConfig dc6 = new CustomerConfig();
        dc6.setType("business_value");
        dc6.setRating((short) 40);
        dc6.setLabel("Tier 2");
        CustomerConfigSet.add(dc6);

        CustomerConfig dc7 = new CustomerConfig();
        dc7.setType("business_criticality");
        dc7.setRating((short) 40);
        dc7.setLabel("Platinum");
        dc7.setDescription("Platinum");
        CustomerConfigSet.add(dc7);

        CustomerConfig dc8 = new CustomerConfig();
        dc8.setType("business_criticality");
        dc8.setRating((short) 10);
        dc8.setLabel("Bronze");
        dc8.setDescription("Bronze");
        CustomerConfigSet.add(dc8);

        CustomerConfig dc9 = new CustomerConfig();
        dc9.setType("public_facing");
        dc9.setRating((short) 10);
        dc9.setLabel("true");
        CustomerConfigSet.add(dc9);

        CustomerConfig dc10 = new CustomerConfig();
        dc10.setType("data_classification_rating");
        dc10.setRating((short) 10);
        dc10.setLabel("Sensitive Personal");
        CustomerConfigSet.add(dc10);

        CustomerConfig dc11 = new CustomerConfig();
        dc11.setType("effort");
        dc11.setRating((short) 5);
        dc11.setMin(51);
        dc11.setMax(99);
        dc11.setLabel("Medium > 25% (50)");
        CustomerConfigSet.add(dc11);

        CustomerConfig dc12 = new CustomerConfig();
        dc12.setType("effort");
        dc12.setRating((short) 5);
        dc12.setMin(0);
        dc12.setMax(49);
        dc12.setLabel("Low < 25%");
        CustomerConfigSet.add(dc12);

        CustomerConfig dc13 = new CustomerConfig();
        dc13.setType("interfaces_count_rating");
        dc13.setRating((short) 30);
        dc13.setLabel("High (>5)");
        CustomerConfigSet.add(dc13);

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setApplications(appSet);
        customer.setCustomerConfigs(CustomerConfigSet);

        AuthUtilsTest.setupMock();

        applicationRules.apply(customer, Optional.empty());
        assertEquals("Medium > 25% (50)", app1.getEffortDerived());

        appSet.remove(app1);
        Application app2 = new Application();
        app2.setName("Application2");
        app2.setUserCount(40);
        app2.setAuditInfo(new AuditInfo());
        appSet.add(app2);

        applicationInfrastructure.setInfrastructure(infrastructure);
        applicationInfrastructure.setApplication(app2);
        applicationInfrastructureSet.add(applicationInfrastructure);
        app2.setInfrastructures(applicationInfrastructureSet);

        appComp.setApplication(app2);
        appComp.setComponent(component);
        appComp.setId(new AppCompId(app2.getId(), component.getId()));
        Set<AppComp> appCompSet1 = new HashSet<>(Arrays.asList(appComp));
        app2.setComponents(appCompSet1);

        applicationRules.apply(customer, Optional.empty());
        assertNull(app2.getEffortDerived());

        appSet.remove(app2);
        Application app3 = new Application();
        app3.setUserCount(40);
        app3.setPublicFacing(true);
        app3.setDataClassification("Sensitive Personal");
        app3.setBusinessCriticality("Bronze");
        app3.setMigrationPattern("Replace");
        app3.setInterfaceRankingDerived("30");
        app3.setAuditInfo(new AuditInfo());
        appSet.add(app3);

        applicationInfrastructure.setInfrastructure(infrastructure);
        applicationInfrastructure.setApplication(app3);
        applicationInfrastructureSet.add(applicationInfrastructure);
        app3.setInfrastructures(applicationInfrastructureSet);

        appComp.setApplication(app3);
        appComp.setComponent(component);
        appComp.setId(new AppCompId(app3.getId(), component.getId()));
        Set<AppComp> appCompSet2 = new HashSet<>(Arrays.asList(appComp));
        app3.setComponents(appCompSet2);

        applicationRules.apply(customer, Optional.empty());
        assertEquals("Low < 25%", app3.getEffortDerived());
    }

    @Test
    public void testSetHealthRag() {
        assert_SetHealthRag("Red","Red","Green");
        assert_SetHealthRag("Red","Red","Green","Green", "Amber");
        assert_SetHealthRag("Red","Red","Green","Green", "Amber","Red");
        assert_SetHealthRag("Red","Green","Red","Green", "Amber");
        assert_SetHealthRag("Amber","Green","None","Green", "Amber");
        assert_SetHealthRag("Amber","Green","Amber","Green", "Amber");
        assert_SetHealthRag("Green","Green","None","Green", "None");
        assert_SetHealthRag("Green","Green","Green");
        assert_SetHealthRag("Green","Green","None");
        assert_SetHealthRag("","None","None");
        assert_SetHealthRag("");
    }

    private void assert_SetHealthRag(String expected, String... entityRAGs) {
        Application app = new Application();
        app.setId(1l);
        List<AppInfra> appInfras = new ArrayList<>();
        List<AppComp> appComps = new ArrayList<>();


        for (int i = 0; i < entityRAGs.length; i+=2) {

            Infrastructure infra = new Infrastructure();
            infra.setId((long)i);
            infra.setHealthRAGDerived(entityRAGs[i]);
            AppInfra appInfra = new AppInfra();
            appInfra.setId(new AppInfraId(app.getId(), infra.getId()));
            appInfra.setApplication(app);
            appInfra.setInfrastructure(infra);
            appInfras.add(appInfra);

            if (i+1 < entityRAGs.length) {
                Component comp = new Component();
                comp.setId((long)i+1);
                comp.setHealthRAGDerived(entityRAGs[i+1]);
                AppComp appComp = new AppComp();
                appComp.setId(new AppCompId(app.getId(), comp.getId()));
                appComp.setApplication(app);
                appComp.setComponent(comp);
                appComps.add(appComp);
            }

        }

        app.setInfrastructures(new HashSet<>(appInfras));
        app.setComponents(new HashSet<>(appComps));
        applicationRules.setHealthRag(app);
        assertEquals(expected, app.getHealthRAGDerived());


    }

    @Test
    public void testMigrationPatternDerivedRule() {
        Application app = new Application();
        app.setId(1l);
        List<AppInfra> appInfras = new ArrayList<>();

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

        AppInfra appInfra = new AppInfra();
        appInfra.setId(new AppInfraId(app.getId(), infrastructure.getId()));
        appInfra.setApplication(app);
        appInfra.setInfrastructure(infrastructure);
        appInfras.add(appInfra);

        AppInfra appInfra1 = new AppInfra();
        appInfra1.setId(new AppInfraId(app.getId(), infrastructure1.getId()));
        appInfra1.setApplication(app);
        appInfra1.setInfrastructure(infrastructure1);
        appInfras.add(appInfra1);

        app.setInfrastructures(new HashSet<>(appInfras));
        infrastructure.setApplications(new HashSet<>(appInfras));
        applicationRules.setMigrationPatternDerived(app);
        assertEquals(app.getMigrationPatternDerived(), MigrationPatternType.UNKNOWN.getType());

        infrastructure.setMigrationPatternDerived("Replatform");
        infrastructure1.setMigrationPatternDerived("Rehost");
        applicationRules.setMigrationPatternDerived(app);
        assertEquals(app.getMigrationPatternDerived(), MigrationPatternType.REPLATFORM.getType());

        infrastructure.setMigrationPatternDerived(null);
        infrastructure1.setMigrationPatternDerived("Rehost");
        applicationRules.setMigrationPatternDerived(app);
        assertEquals(app.getMigrationPatternDerived(), MigrationPatternType.UNKNOWN.getType());

        infrastructure.setMigrationPatternDerived(null);
        infrastructure1.setMigrationPatternDerived(null);
        applicationRules.setMigrationPatternDerived(app);
        assertEquals(app.getMigrationPatternDerived(), MigrationPatternType.UNKNOWN.getType());


    }

    @Test
    void testSetTechnologyRules() {

        Set<Application> applicationSet = new HashSet<>();

        Technology validTechnology = new Technology();
        validTechnology.setName("Java/OpenJDK");
        validTechnology.setVersion("8");

        Application appWithTechnology = new Application();
        appWithTechnology.setId(1L);
        appWithTechnology.setAuditInfo(new AuditInfo());
        appWithTechnology.setTechnologies(new HashSet<>(Arrays.asList(validTechnology)));
        validTechnology.setApplication(appWithTechnology);

        Technology techWithoutVersion = new Technology();
        techWithoutVersion.setName("Microsoft .NET Framework");

        Application appWithoutTechVersion = new Application();
        appWithoutTechVersion.setId(3L);
        appWithoutTechVersion.setAuditInfo(new AuditInfo());
        appWithoutTechVersion.setTechnologies(new HashSet<>(Arrays.asList(techWithoutVersion)));
        techWithoutVersion.setApplication(appWithoutTechVersion);

        Technology techWithRandomNameAndVersion = new Technology();
        techWithRandomNameAndVersion.setName("Test12345678");
        techWithRandomNameAndVersion.setVersion("1234567890");

        Application appWithRandomTechValues = new Application();
        appWithRandomTechValues.setId(5L);
        appWithRandomTechValues.setAuditInfo(new AuditInfo());
        appWithRandomTechValues.setTechnologies(new HashSet<>(Arrays.asList(techWithRandomNameAndVersion)));
        techWithRandomNameAndVersion.setApplication(appWithRandomTechValues);

        MatchedProduct outOfSupportPT = MatchedProduct.builder().version(outOfSupportVersion()).build();
        MatchedProduct inSupportPT = MatchedProduct.builder().version(inSupportVersion()).build();
        MatchedProduct extendedSupportPT = MatchedProduct.builder().version(extendedSupportVersion()).build();

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setApplications(applicationSet);

        customer.setApplications(new HashSet<>(Arrays.asList(appWithTechnology)));
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(inSupportPT));
        applicationRules.setTechnologyHealthRag(appWithTechnology);
        assertEquals("Green", appWithTechnology.getTechnologies().stream().findFirst().get().getHealthRagDerived());
        assertEquals("Mainstream", appWithTechnology.getTechnologies().stream().findFirst().get().getSupportStatus());
        assertEquals(inSupportPT.getVersion().getEndOfSupportDate(), appWithTechnology.getTechnologies().stream().findFirst().get().getEndOfLifeDate());

        reset(productsService, applicationRepository);
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(extendedSupportPT));
        applicationRules.setTechnologyHealthRag(appWithTechnology);
        assertEquals("Amber", appWithTechnology.getTechnologies().stream().findFirst().get().getHealthRagDerived());
        assertEquals("Extended", appWithTechnology.getTechnologies().stream().findFirst().get().getSupportStatus());
        assertEquals(extendedSupportPT.getVersion().getEndOfSupportDate(), appWithTechnology.getTechnologies().stream().findFirst().get().getEndOfLifeDate());

        reset(productsService, applicationRepository);
        when(productsService.fuzzySearch(any(), any(), any())).thenReturn(Optional.of(outOfSupportPT));
        applicationRules.setTechnologyHealthRag(appWithTechnology);
        assertEquals("Red", appWithTechnology.getTechnologies().stream().findFirst().get().getHealthRagDerived());
        assertEquals("Out Of Support", appWithTechnology.getTechnologies().stream().findFirst().get().getSupportStatus());
        assertEquals(outOfSupportPT.getVersion().getEndOfSupportDate(), appWithTechnology.getTechnologies().stream().findFirst().get().getEndOfLifeDate());

        customer.setApplications(new HashSet<>(Arrays.asList(appWithoutTechVersion)));
        reset(productsService, applicationRepository);
        applicationRules.setTechnologyHealthRag(appWithoutTechVersion);
        assertNull(appWithoutTechVersion.getTechnologies().stream().findFirst().get().getHealthRagDerived());
        assertNull(appWithoutTechVersion.getTechnologies().stream().findFirst().get().getSupportStatus());
        assertNull(appWithoutTechVersion.getTechnologies().stream().findFirst().get().getEndOfLifeDate());

        customer.setApplications(new HashSet<>(Arrays.asList(appWithRandomTechValues)));
        reset(productsService, applicationRepository);
        applicationRules.setTechnologyHealthRag(appWithRandomTechValues);
        assertNull(appWithRandomTechValues.getTechnologies().stream().findFirst().get().getHealthRagDerived());
        assertNull(appWithRandomTechValues.getTechnologies().stream().findFirst().get().getSupportStatus());
        assertNull(appWithRandomTechValues.getTechnologies().stream().findFirst().get().getEndOfLifeDate());
    }

}