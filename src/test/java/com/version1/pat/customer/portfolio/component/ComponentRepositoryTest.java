package com.version1.pat.customer.portfolio.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompId;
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
class ComponentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ComponentRepository componentRepository;

    @Autowired
    private InfraCompRepository infraCompRepository;

    @Autowired
    private CustomerRepository customerRepository;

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

        Component component = new Component();
        component.setId(1L);
        component.setComponentName("Test Component");
        component.setCustomer(customer);
        entityManager.merge(component);

        Component component2 = new Component();
        component2.setId(2L);
        component2.setComponentName("Test Component 2");
        component2.setCustomer(customer);
        entityManager.merge(component2);

        Customer customer2 = new Customer();
        customer2.setId(2L);
        customer2.setCustomerName("Client2");
        customer2.setStatus("Review");
        customer2.setComment("2 Week Notification");
        customer2.setAuditInfo(auditInfo);
        entityManager.merge(customer2);

        Component component3 = new Component();
        component3.setId(3L);
        component3.setCustomer(customer2);
        component3.setComponentName("Test Component 3");
        entityManager.merge(component3);

        Component component4 = new Component();
        component4.setId(4L);
        component4.setComponentName("Test Component 4");
        component4.setCustomer(customer);
        entityManager.merge(component4);

        Set<Component> components =  new HashSet<>(Arrays.asList(component, component2));

        Application application = new Application();
        application.setId(1L);
        application.setCustomer(customer);
        entityManager.merge(application);

        AppComp appComp1 = new AppComp();
        appComp1.setComponent(component);
        appComp1.setApplication(application);
        appComp1.setId(new AppCompId(application.getId(), component.getId()));
        entityManager.merge(appComp1);

        AppComp appComp2 = new AppComp();
        appComp2.setComponent(component2);
        appComp2.setApplication(application);
        appComp2.setId(new AppCompId(application.getId(), component.getId()));
        entityManager.merge(appComp2);

        application.setComponents(new HashSet<>(Arrays.asList(appComp1,appComp2)));

        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setId(1L);
        infrastructure.setName("Infra Mock");
        entityManager.merge(infrastructure);

        customer.setComponents(components);
        Set<Application> appSet = new HashSet<>(List.of(application));
        customer.setApplications(appSet);
        Set<Infrastructure> infraSet = new HashSet<>(List.of(infrastructure));
        customer.setInfrastructures(infraSet);
        entityManager.merge(customer);

        InfraComp infraComp1 = new InfraComp();
        infraComp1.setComponent(component);
        infraComp1.setInfrastructure(infrastructure);
        infraComp1.setId(new InfraCompId(component.getId(), infrastructure.getId()));
        entityManager.merge(infraComp1);

        InfraComp infraComp2 = new InfraComp();
        infraComp2.setComponent(component2);
        infraComp2.setInfrastructure(infrastructure);
        infraComp2.setId(new InfraCompId(component2.getId(), infrastructure.getId()));
        entityManager.merge(infraComp2);

        component.setInfrastructures(new HashSet<>(Arrays.asList(infraComp1, infraComp2)));
        component.setApplications(new HashSet<>(Arrays.asList(appComp1)));
        infrastructure.setComponents(new HashSet<>(Arrays.asList(infraComp1, infraComp2)));
        component2.setInfrastructures(new HashSet<>(Arrays.asList(infraComp2)));
        component2.setApplications(new HashSet<>(Arrays.asList(appComp2)));
        entityManager.merge(component);
        entityManager.merge(infrastructure);
        entityManager.merge(component2);
    }

    @Test
    public void context(){
        assertNotNull(entityManager);
        assertNotNull(componentRepository);
        assertNotNull(customerRepository);
    }

    @Test
    void testGetComponentCount() {
        Long actual = componentRepository.getComponentCount(1L);
        assertEquals(3, actual);
    }

    @Test
    void getUnlinkedComponentsForInfrastructure() {
        List<Component> actual = componentRepository.getUnlinkedComponentsForInfrastructure(1L, 1L);
        assertEquals(1, actual.size());
        assertEquals("Test Component 4", actual.get(0).getComponentName());
    }

    @Test
    void getUnlinkedComponentsForApplication() {
        List<Component> actual = componentRepository.getUnlinkedComponentsForApplication(1L, 1L);
        assertEquals(2, actual.size());
        assertEquals("Test Component 2", actual.get(0).getComponentName());
    }

    @Test
    void getComponentsForCustomer() {
        List<Component> actual = componentRepository.getComponentsForCustomer(1L);
        assertEquals(3, actual.size());
        assertEquals("Test Component", actual.get(0).getComponentName());
        assertEquals("Test Component 2", actual.get(1).getComponentName());
        assertEquals("Test Component 4", actual.get(2).getComponentName());
    }

    @Test
    void getComponentsForInfrastructure() {
        List<Component> actual = componentRepository.getComponentsForInfrastructure(1L, 1L);
        assertEquals(2, actual.size());
        assertEquals("Test Component", actual.get(0).getComponentName());
        assertEquals("Test Component 2", actual.get(1).getComponentName());
    }

    @Test
    void getComponentsForApplication() {
        List<Component> actual = componentRepository.getComponentsForApplication(1L, 1L);
        assertEquals(1, actual.size());
        assertEquals("Test Component", actual.get(0).getComponentName());
    }

    @Test
    void getUnlinkedComponentsForMigration() {
        List<Component> actual = componentRepository.getUnlinkedComponentsForMigration(1L);
        assertEquals(3, actual.size());
        assertEquals("Test Component", actual.get(0).getComponentName());
    }
    @Test
    void getLinkedComponentsForMigration() {
        List<Component> actual = componentRepository.getLinkedComponentsForMigration(1L);
        assertEquals(0, actual.size());
    }
}