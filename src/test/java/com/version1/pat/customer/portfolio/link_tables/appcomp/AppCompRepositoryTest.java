package com.version1.pat.customer.portfolio.link_tables.appcomp;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.component.Component;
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
class AppCompRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AppCompRepository applicationComponentRepository;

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

        Application app = new Application();
        app.setId(1L);
        app.setName("Test Application");
        app.setCustomer(customer);
        app.setAuditInfo(auditInfo);
        entityManager.merge(app);

        Component comp = new Component();
        comp.setId(1L);
        comp.setComponentName("Test Component");
        comp.setCustomer(customer);
        comp.setAuditInfo(auditInfo);
        entityManager.merge(comp);

        Set<Component> compSet = new HashSet<>(List.of(comp));
        Set<Application> appSet = new HashSet<>(List.of(app));

        AppComp appComp = new AppComp();
        appComp.setComponent(comp);
        appComp.setApplication(app);
        appComp.setId(new AppCompId(app.getId(), comp.getId()));
        entityManager.merge(appComp);

        app.setComponents(new HashSet<>(Arrays.asList(appComp)));
        comp.setApplications(new HashSet<>(Arrays.asList(appComp)));

        entityManager.merge(comp);
        entityManager.merge(app);
    }

    @Test
    public void context(){
        assertNotNull(entityManager);
        assertNotNull(applicationComponentRepository);
        assertNotNull(customerRepository);
    }

    @Test
    void findByCustomerId() {
        List<AppComp> actual = applicationComponentRepository.findByCustomerId(1L);
        assertEquals(1, actual.size());
        assertEquals("Test Application", actual.get(0).getApplication().getName());
        assertEquals("Test Component", actual.get(0).getComponent().getComponentName());
    }

    @Test
    void findLinkRecordsByCustomerId() {
        List<LinkRecord> actual = applicationComponentRepository.findLinkRecordsByCustomerId(1L);
        assertEquals(1, actual.size());
        assertEquals("1_1", actual.get(0).getId());
    }
}