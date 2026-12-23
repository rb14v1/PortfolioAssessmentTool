package com.version1.pat.customer.portfolio.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompId;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompRepository;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraRepository;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompId;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompRepository;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ApplicationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AppInfraRepository applicationInfrastructureRepository;

    @Autowired
    private AppCompRepository applicationComponentRepository;

    @Autowired
    private InfraCompRepository infrastructureComponentRepository;

    @BeforeEach
    void setUp() {
        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setCustomerName("Client");
        customer.setStatus("Review");
        customer.setComment("1 Week Notification");
        customer.setAuditInfo(auditInfo);
        entityManager.merge(customer);

        Application application = new Application();
        application.setId(1L);
        application.setName("Test App");
        application.setInScope(true);

        Application application2 = new Application();
        application2.setId(2L);
        application2.setName("Test App 2");

        Set<Application> appSet2 = new HashSet<>(Arrays.asList(application,application2));
        Set<Application> appSet = new HashSet<>(List.of(application));

        Infrastructure infra = new Infrastructure();
        infra.setId(1L);
        infra.setName("Infra Test");
        infra.setTier1StorageCount((short) 1);
        infra.setTier2StorageCount((short) 2);
        infra.setTier3StorageCount((short) 3);
        infra.setTier4StorageCount((short) 4);
        entityManager.merge(infra);

        Infrastructure infra2 = new Infrastructure();
        infra2.setId(2L);
        infra2.setName("Infra Test 2");
        entityManager.merge(infra2);

        Set<Infrastructure> infraSet = new HashSet<>(Arrays.asList(infra, infra2));

        customer.setApplications(appSet);
        application.setCustomer(customer);
        application2.setCustomer(customer);
        infra.setCustomer(customer);

        entityManager.merge(application);
        entityManager.merge(application2);
        entityManager.merge(infra);

        Component comp = new Component();
        comp.setId(1L);
        comp.setComponentName("Test Database");
        comp.setComponentType("database");
        comp.setDatabaseSize(BigDecimal.valueOf(25));
        comp.setCustomer(customer);
        entityManager.merge(comp);

        Component comp2 = new Component();
        comp2.setId(2L);
        comp2.setComponentName("Test Database 2");
        comp2.setComponentType("database");
        entityManager.merge(comp2);
        Set<Component> compSet = new HashSet<>(Arrays.asList(comp, comp2));

        Dependency dependency = new Dependency();
        dependency.setId(1L);
        dependency.setDependencyType("Db");
        dependency.setCustomer(customer);
        dependency.setApplication(application);
        entityManager.merge(dependency);

        Dependency dependency2 = new Dependency();
        dependency2.setId(2L);
        dependency2.setDependencyType("Db 2");
        dependency2.setApplication(application);
        entityManager.merge(dependency2);

        Set<Dependency> dependencySet = new HashSet<>(Arrays.asList(dependency, dependency2));

        AppInfra applicationInfrastructure = new AppInfra();
        applicationInfrastructure.setInfrastructure(infra);
        applicationInfrastructure.setApplication(application);
        applicationInfrastructure.setId(new AppInfraId(application.getId(), infra.getId()));
        applicationInfrastructureRepository.save(applicationInfrastructure);
        Set<AppInfra> applicationInfrastructureSet = new HashSet<>(Arrays.asList(applicationInfrastructure));

        AppComp appComp1 = new AppComp();
        appComp1.setApplication(application);
        appComp1.setComponent(comp);
        appComp1.setId(new AppCompId(application.getId(), comp.getId()));
        applicationComponentRepository.save(appComp1);

        InfraComp infraComp1 = new InfraComp();
        infraComp1.setComponent(comp);
        infraComp1.setInfrastructure(infra);
        infraComp1.setId(new InfraCompId(comp.getId(), infra.getId()));
        infrastructureComponentRepository.save(infraComp1);

        InfraComp infraComp2 = new InfraComp();
        infraComp2.setComponent(comp2);
        infraComp2.setInfrastructure(infra);
        infraComp2.setId(new InfraCompId(comp2.getId(), infra.getId()));
        infrastructureComponentRepository.save(infraComp2);

//        AppComp appComp2 = new AppComp();
//        appComp1.setApplication(application2);
//        appComp1.setComponent(comp);
//        appComp1.setId(new AppCompId(application2.getId(), comp.getId()));
//
//        AppComp appComp3 = new AppComp();
//        appComp1.setApplication(application);
//        appComp1.setComponent(comp2);
//        appComp1.setId(new AppCompId(application.getId(), comp2.getId()));
//        applicationComponentRepository.saveAll(new HashSet<>(Arrays.asList(appComp1, appComp2, appComp3)));

        customer.setComponents(compSet);
        customer.setInfrastructures(infraSet);
        customer.setDependencies(dependencySet);
        application.setInfrastructures(applicationInfrastructureSet);
        application.setDependencies(dependencySet);
        application.setComponents(new HashSet<>(Arrays.asList(appComp1)));
        infra.setApplications(applicationInfrastructureSet);
        infra.setComponents(new HashSet<>(Arrays.asList(infraComp1, infraComp2)));
        comp.setApplications(new HashSet<>(Arrays.asList(appComp1)));
        entityManager.merge(infra);
        entityManager.merge(customer);
        entityManager.merge(application);
    }

    @Test
    public void context(){
        assertNotNull(entityManager);
        assertNotNull(applicationRepository);
        assertNotNull(customerRepository);
    }

    @Test
    void getComponentCount() {
        Long actual = applicationRepository.getComponentCount(1L);
        assertEquals(1, actual);
    }

    @Test
    void getInfrastructureCount() {
        Long actual = applicationRepository.getInfrastructureCount(1L);
        assertEquals(1, actual);
    }

    @Test
    void getDatabaseCount() {
        Long actual = applicationRepository.getDatabaseCount(1L);
        assertEquals(1, actual);
    }

    @Test
    void getSumOfDatabaseSize() {
        BigDecimal actual = applicationRepository.getSumOfDatabaseSize(1L);
        assertTrue(actual.compareTo(BigDecimal.valueOf(25)) == 0);
    }

    @Test
    void getDependencyCount() {
        Long actual = applicationRepository.getDependencyCount(1L);
        assertEquals(2, actual);
    }

    @Test
    void getApplicationCount() {
        Long actual = applicationRepository.getApplicationCount(1L);
        assertEquals(2, actual);
    }

    @Test
    void getUnlinkedApplicationsForInfrastructure() {
        List<Application> actual = applicationRepository.getUnlinkedApplicationsForInfrastructure(1L, 2L);
        assertEquals(2, actual.size());
        assertEquals("Test App", actual.get(0).getName());
        assertEquals("Test App 2", actual.get(1).getName());
    }

    @Test
    void getUnlinkedApplicationsForComponent() {
        List<Application> actual = applicationRepository.getUnlinkedApplicationsForComponent(1L, 2L);
        assertEquals(2, actual.size());
        assertEquals("Test App", actual.get(0).getName());
    }

    @Test
    void getUnlinkedApplicationsForDependency() {
        List<Application> actual = applicationRepository.getUnlinkedApplicationsForDependency(1L, 2L);
        assertEquals(1, actual.size());
        assertEquals("Test App 2", actual.get(0).getName());
    }

    @Test
    void getSumOfTierStorage() {
        Long actual = applicationRepository.getSumOfTierStorage(1L);
        assertEquals(10, actual);
    }

    @Test
    void getApplicationsForCustomer() {
        List<Application> actual = applicationRepository.getApplicationsForCustomer(1L);
        assertEquals(2, actual.size());
        assertEquals("Test App", actual.get(0).getName());
        assertEquals("Test App 2", actual.get(1).getName());
    }

    @Test
    void getApplicationsForInfrastructure() {
        List<Application> actual = applicationRepository.getApplicationsForInfrastructure(1L, 1L);
        assertEquals(1, actual.size());
        assertEquals("Test App", actual.get(0).getName());
    }

    @Test
    void getApplicationsForComponent() {
        List<Application> actual = applicationRepository.getApplicationsForComponent(1L, 1L);
        assertEquals(1, actual.size());
        assertEquals("Test App", actual.get(0).getName());
    }

    @Test
    void findAppDependencyLinkRecordsByCustomerId() {
        List<LinkRecord> actual = applicationRepository.findAppDependencyLinkRecordsByCustomerId(1L);
        assertEquals("1_1", actual.get(0).getId());
        assertEquals("1_2", actual.get(1).getId());
    }

    @Test
    void getUnlinkedApplicationsForMigration() {
        List<Application> actual = applicationRepository.getUnlinkedApplicationsForMigration(1L);
        assertEquals(1, actual.size());
        assertEquals("Test App", actual.get(0).getName());
    }

    @Test
    void getLinkedApplicationsForMigration() {
        List<Application> actual = applicationRepository.getLinkedApplicationsForMigration(1L);
        assertEquals(0, actual.size());
    }
}