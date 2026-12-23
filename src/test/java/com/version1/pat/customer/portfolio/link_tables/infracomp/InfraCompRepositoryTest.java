package com.version1.pat.customer.portfolio.link_tables.infracomp;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


@DataJpaTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class InfraCompRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private InfraCompRepository infrastructureComponentRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    void setUp() {
        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Pradeep Maiya");

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setCustomerName("Client");
        customer.setStatus("Review");
        customer.setComment("1 Week Notification");
        customer.setAuditInfo(auditInfo);
        entityManager.merge(customer);

        Infrastructure infra = new Infrastructure();
        infra.setId(1L);
        infra.setName("Test Infrastructure");
        infra.setCustomer(customer);
        infra.setAuditInfo(auditInfo);
        entityManager.merge(infra);

        Component comp = new Component();
        comp.setId(1L);
        comp.setComponentName("Test Component");
        comp.setCustomer(customer);
        comp.setAuditInfo(auditInfo);
        entityManager.merge(comp);

        Set<Component> compSet = new HashSet<>(List.of(comp));
        Set<Infrastructure> infraSet = new HashSet<>(List.of(infra));

        InfraComp infraComp = new InfraComp();
        infraComp.setInfrastructure(infra);
        infraComp.setComponent(comp);
        infraComp.setId(new InfraCompId(comp.getId(), infra.getId()));
        entityManager.merge(infraComp);

        infra.setComponents(new HashSet<>(Arrays.asList(infraComp)));
        comp.setInfrastructures(new HashSet<>(Arrays.asList(infraComp)));

        entityManager.merge(comp);
        entityManager.merge(infra);
    }

    @Test
    public void context(){
        assertNotNull(entityManager);
        assertNotNull(infrastructureComponentRepository);
        assertNotNull(customerRepository);
    }

    @Test
    void findByCustomerId() {
        List<InfraComp> actual = infrastructureComponentRepository.findByCustomerId(1L);
        assertEquals(1, actual.size());
        assertEquals("Test Infrastructure", actual.get(0).getInfrastructure().getName());
        assertEquals("Test Component", actual.get(0).getComponent().getComponentName());
    }

    @Test
    void findLinkRecordsByCustomerId() {
        List<LinkRecord> actual = infrastructureComponentRepository.findLinkRecordsByCustomerId(1L);
        assertEquals(1, actual.size());
        assertEquals("1_1", actual.get(0).getId());
    }
}