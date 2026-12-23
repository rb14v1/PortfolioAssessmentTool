package com.version1.pat.carboncalculator.carbonfootprint;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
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
class CarbonFootprintRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CarbonFootprintRepository carbonFootprintRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    @BeforeEach
    public void setUp() {
        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setCustomerName("Client");
        customer.setStatus("Review");
        customer.setComment("1 Week Notification");
        customer.setAuditInfo(auditInfo);
        entityManager.merge(customer);

        Infrastructure infra = new Infrastructure();
        infra.setId(1L);
        infra.setName("Infra One");
        entityManager.merge(infra);

        CarbonFootprint carbonFootprint = new CarbonFootprint();
        carbonFootprint.setId(1L);
        carbonFootprint.setClientId("testId");
        carbonFootprint.setInfrastructure(infra);
        carbonFootprint.setYear(1);
        carbonFootprint.setCustomer(customer);
        entityManager.merge(carbonFootprint);

        CarbonFootprint carbonFootprint2 = new CarbonFootprint();
        carbonFootprint2.setId(2L);
        carbonFootprint2.setClientId("testId");
        carbonFootprint2.setInfrastructure(infra);
        carbonFootprint2.setYear(2);
        carbonFootprint2.setCustomer(customer);
        entityManager.merge(carbonFootprint2);

    }

    @Test
    public void context() {
        assertNotNull(entityManager);
        assertNotNull(carbonFootprintRepository);
        assertNotNull(customerRepository);
        assertNotNull(infrastructureRepository);
    }

    @Test
    void testFindExistingClientId() {
        String actual = carbonFootprintRepository.findExistingClientId(1L);
        assertEquals("testId", actual);
    }

    @Test
    void testGetCarbonFootprintForCustomer() {
        List<CarbonFootprint> actual = carbonFootprintRepository.getCarbonFootprintForCustomer(1L);
        assertEquals(2, actual.size());
    }

    @Test
    void getFindByInfrastructureId() {
        List<CarbonFootprint> actual = carbonFootprintRepository.findByInfrastructureId(1L, 1L);
        assertEquals(2, actual.size());
        assertEquals(1L, actual.get(0).getId());
        assertEquals(1, actual.get(0).getYear());
        assertEquals(2L, actual.get(1).getId());
        assertEquals(2, actual.get(1).getYear());
    }

    @Test
    void testFindByInfrastructureIdAndYear() {
        CarbonFootprint actual = carbonFootprintRepository.findByInfrastructureIdAndYear(1L, 1, 1L);
        assertEquals("testId", actual.getClientId());
        assertEquals(1, actual.getYear());
    }
}