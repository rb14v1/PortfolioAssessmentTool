package com.version1.pat.customer.portfolio.link_tables.appinfra;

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
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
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
class AppInfraRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private AppInfraRepository applicationInfrastructureRepository;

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

        Infrastructure infra = new Infrastructure();
        infra.setId(1L);
        infra.setName("Test Infrastructure");
        infra.setCustomer(customer);
        infra.setAuditInfo(auditInfo);
        entityManager.merge(infra);

        AppInfra applicationInfrastructure = new AppInfra();
        applicationInfrastructure.setInfrastructure(infra);
        applicationInfrastructure.setApplication(app);
        applicationInfrastructure.setId(new AppInfraId(app.getId(),infra.getId()));
        applicationInfrastructureRepository.save(applicationInfrastructure);
        Set<AppInfra> applicationInfrastructureSet = new HashSet<>(Arrays.asList(applicationInfrastructure));


        app.setInfrastructures(applicationInfrastructureSet);
        infra.setApplications(applicationInfrastructureSet);

        entityManager.merge(infra);
        entityManager.merge(app);
    }

    @Test
    public void context(){
        assertNotNull(entityManager);
        assertNotNull(applicationInfrastructureRepository);
        assertNotNull(customerRepository);
    }

    @Test
    public void testFindByCustomerId() {
        List<AppInfra> actual = applicationInfrastructureRepository.findByCustomerId(1L);
        assertEquals(1, actual.size());
        assertEquals("Test Application", actual.get(0).getApplication().getName());
        assertEquals("Test Infrastructure", actual.get(0).getInfrastructure().getName());
    }

    @Test
    public void testFindLinkRecordsByCustomerId() {
        List<LinkRecord> actual = applicationInfrastructureRepository.findLinkRecordsByCustomerId(1L);
        assertEquals(1, actual.size());
        assertEquals("1_1", actual.get(0).getId());
    }
}