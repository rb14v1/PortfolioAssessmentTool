package com.version1.pat.customer.portfolio.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraRepository;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompId;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompRepository;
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
class InfrastructureRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AppInfraRepository applicationInfrastructureRepository;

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

        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setId(1L);
        infrastructure.setName("Infra Test");
        infrastructure.setInScope(true);
        infrastructure.setCustomer(customer);
        entityManager.merge(infrastructure);

        Infrastructure infrastructure2 = new Infrastructure();
        infrastructure2.setId(2L);
        infrastructure2.setName("Infra Test 2");
        infrastructure2.setCustomer(customer);
        entityManager.merge(infrastructure2);

        Infrastructure infrastructure3 = new Infrastructure();
        infrastructure3.setId(3L);
        infrastructure3.setName("Infra Test 3");
        infrastructure3.setCustomer(customer);
        entityManager.merge(infrastructure3);

        Set<Infrastructure> infraSet = new HashSet<>(Arrays.asList(infrastructure, infrastructure2));
        customer.setInfrastructures(infraSet);
        entityManager.merge(customer);

        Application application = new Application();
        application.setId(1L);
        application.setCustomer(customer);
        entityManager.merge(application);

        AppInfra applicationInfrastructure = new AppInfra();
        applicationInfrastructure.setInfrastructure(infrastructure);
        applicationInfrastructure.setApplication(application);
        applicationInfrastructure.setId(new AppInfraId(application.getId(),infrastructure.getId()));
        Set<AppInfra> applicationInfrastructureSet = new HashSet<>(Arrays.asList(applicationInfrastructure));
        applicationInfrastructureRepository.save(applicationInfrastructure);

        application.setInfrastructures(applicationInfrastructureSet);

        Component component = new Component();
        component.setId(1L);
        component.setCustomer(customer);
        component.setComponentName("Test Component");
        entityManager.merge(component);

        InfraComp infraComp1 = new InfraComp();
        infraComp1.setComponent(component);
        infraComp1.setInfrastructure(infrastructure);
        infraComp1.setId(new InfraCompId(component.getId(), infrastructure.getId()));
        entityManager.merge(infraComp1);

        InfraComp infraComp2 = new InfraComp();
        infraComp2.setComponent(component);
        infraComp2.setInfrastructure(infrastructure2);
        infraComp2.setId(new InfraCompId(component.getId(), infrastructure2.getId()));
        entityManager.merge(infraComp2);

        component.setInfrastructures(new HashSet<>(Arrays.asList(infraComp1, infraComp2)));

        Set<Application> appSet = new HashSet<>(List.of(application));
        customer.setApplications(appSet);
        Set<Component> compSet = new HashSet<>(List.of(component));
        customer.setComponents(compSet);
        entityManager.merge(customer);

        infrastructure.setApplications(applicationInfrastructureSet);
        infrastructure.setComponents(new HashSet<>(Arrays.asList(infraComp1, infraComp2)));
        entityManager.merge(infrastructure);

        infrastructure2.setApplications(applicationInfrastructureSet);
        entityManager.merge(infrastructure2);
    }

    @Test
    public void context(){
        assertNotNull(entityManager);
        assertNotNull(infrastructureRepository);
        assertNotNull(customerRepository);
    }

    @Test
    void getInfrastructureCount() {
        Long actual = infrastructureRepository.getInfrastructureCount(1L);
        assertEquals(3, actual);
    }

    @Test
    void getUnlinkedInfrastructuresForComponent() {
        List<Infrastructure> actual = infrastructureRepository.getUnlinkedInfrastructuresForComponent(1L, 1L);
        assertEquals(1, actual.size());
        assertEquals("Infra Test 3", actual.get(0).getName());
    }

    @Test
    void getUnlinkedInfrastructuresForApplication() {
        List<Infrastructure> actual = infrastructureRepository.getUnlinkedInfrastructuresForApplication(1L, 1L);
        assertEquals(2, actual.size());
        assertEquals("Infra Test 2", actual.get(0).getName());
    }

    @Test
    void getInfrastructuresForCustomer() {
        List<Infrastructure> actual = infrastructureRepository.getInfrastructuresForCustomer(1L);
        assertEquals(3, actual.size());
        assertEquals("Infra Test", actual.get(0).getName());
        assertEquals("Infra Test 2", actual.get(1).getName());
        assertEquals("Infra Test 3", actual.get(2).getName());
    }

    @Test
    void getInfrastructuresForApplication() {
        List<Infrastructure> actual = infrastructureRepository.getInfrastructuresForApplication(1L, 1L);
        assertEquals(1, actual.size());
        assertEquals("Infra Test", actual.get(0).getName());
    }

    @Test
    void getInfrastructuresForComponent() {
        List<Infrastructure> actual = infrastructureRepository.getInfrastructuresForComponent(1L, 1L);
        assertEquals(2, actual.size());
        assertEquals("Infra Test", actual.get(0).getName());
        assertEquals("Infra Test 2", actual.get(1).getName());
    }

    @Test
    void getUnlinkedInfrastructuresForMigration() {
        List<Infrastructure> actual = infrastructureRepository.getUnlinkedInfrastructuresForMigration(1L);
        assertEquals(1, actual.size());
        assertEquals("Infra Test", actual.get(0).getName());
    }
    @Test
    void getLinkedInfrastructuresForMigration() {
        List<Infrastructure> actual = infrastructureRepository.getLinkedInfrastructuresForMigration(1L);
        assertEquals(0, actual.size());
    }
}