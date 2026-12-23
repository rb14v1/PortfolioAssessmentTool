package com.version1.pat.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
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
class CustomerRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    public void context(){
        assertNotNull(entityManager);
        assertNotNull(customerRepository);
    }

    @Test
    void testGetCount() {

        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        Customer customerOne = new Customer();
        customerOne.setId(1L);
        customerOne.setCustomerName("ESB");
        customerOne.setStatus("Review");
        customerOne.setComment("1 Week Notification");
        customerOne.setAuditInfo(auditInfo);
        entityManager.merge(customerOne);

        Customer customerTwo = new Customer();
        customerTwo.setId(2L);
        customerTwo.setCustomerName("Fourth");

        customerTwo.setStatus("Review");
        customerTwo.setComment("2 Week Notification");
        customerTwo.setAuditInfo(auditInfo);
        entityManager.merge(customerTwo);

        entityManager.flush();

        String actual = customerRepository.getCount();

        assertEquals(2, Integer.parseInt(actual));
    }
}