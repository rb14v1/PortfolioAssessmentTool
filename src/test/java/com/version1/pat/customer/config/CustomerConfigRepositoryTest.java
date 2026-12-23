package com.version1.pat.customer.config;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class CustomerConfigRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CustomerConfigRepository CustomerConfigRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @BeforeEach
    public void setup() {
        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        Customer customer = new Customer();
        customer.setId(1L);
        customer.setCustomerName("Client");
        customer.setStatus("Review");
        customer.setComment("1 Week Notification");
        customer.setAuditInfo(auditInfo);
        entityManager.merge(customer);

        CustomerConfig customerConfig = new CustomerConfig();
        customerConfig.setId(1L);
        customerConfig.setMin(10);
        customerConfig.setMax(10);
        customerConfig.setCode("Ver1");
        customerConfig.setLabel("version 1");
        customerConfig.setSortOrder((short) 2);
        customerConfig.setType("Type");
        customerConfig.setDescription("Customer Config Description");
        customerConfig.setCustomer(customer);
        entityManager.merge(customerConfig);

        CustomerConfig customerConfigNullCustomer = new CustomerConfig();
        customerConfigNullCustomer.setId(2L);
        customerConfigNullCustomer.setMin(10);
        customerConfigNullCustomer.setMax(10);
        customerConfigNullCustomer.setCode("Ver2");
        customerConfigNullCustomer.setLabel("version 2");
        customerConfigNullCustomer.setSortOrder((short) 2);
        customerConfigNullCustomer.setType("Type 2");
        customerConfigNullCustomer.setDescription("Customer Config Description");
        customerConfigNullCustomer.setCustomer(null);
        entityManager.merge(customerConfigNullCustomer);

        customer.setCustomerConfigs(Set.of(customerConfig));
        entityManager.merge(customer);
    }

    @Test
    public void context(){
        assertNotNull(entityManager);
        assertNotNull(CustomerConfigRepository);
        assertNotNull(customerRepository);
    }

    @Test
    public void testFindByMinMax() {
        String actual = CustomerConfigRepository.findByMinMax("Type",10);
        assertEquals("version 1", actual);
    }

    @Test
    public void testGetCustomerConfigsForCustomer() {
        List<CustomerConfig> actual = CustomerConfigRepository.getCustomerConfigs(1L);
        assertEquals(1, actual.size());
        assertEquals("version 1", actual.get(0).getLabel());
    }

    @Test
    public void testGetDefaultCustomerConfigs() {
        List<CustomerConfig> actual = CustomerConfigRepository.getDefaultCustomerConfigs();
        assertEquals(1, actual.size());
        assertEquals("version 2", actual.get(0).getLabel());
    }
}