package com.version1.pat.customer.portfolio.dependency;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.portfolio.application.Application;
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
class DependencyRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DependencyRepository dependencyRepository;

    @Autowired
    private CustomerRepository customerRepository;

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

        Dependency dependency = new Dependency();
        dependency.setId(1L);
        dependency.setDependencyType("DB");
        dependency.setCustomer(customer);
        entityManager.merge(dependency);

        Dependency dependencyTwo = new Dependency();
        dependencyTwo.setId(2L);
        dependencyTwo.setCustomer(customer);
        dependencyTwo.setDependencyType("Repo");
        entityManager.merge(dependencyTwo);

        Set<Dependency> dependencies = new HashSet<>();
        dependencies.add(dependency);
        Application application = new Application();
        application.setId(1L);
        application.setDependencies(dependencies);
        application.setCustomer(customer);
        entityManager.merge(application);
    }

    @Test
    public void context(){
        assertNotNull(entityManager);
        assertNotNull(dependencyRepository);
        assertNotNull(customerRepository);
    }

    @Test
    void testGetDependencyCount() {
        Long actual = dependencyRepository.getDependencyCount(1L);
        assertEquals(2, actual);
    }

    @Test
    void getUnlinkedDependenciesForApplication() {
        List<Dependency> actual = dependencyRepository.getUnlinkedDependenciesForApplication(1L, 1L);
        assertEquals(2, actual.size());
        assertEquals("DB", actual.get(0).getDependencyType());
        assertEquals("Repo", actual.get(1).getDependencyType());
    }

    @Test
    void testGetDependenciesForCustomer() {
        List<Dependency> actual = dependencyRepository.getDependenciesForCustomer(1L);
        assertEquals(2, actual.size());
        assertEquals("DB", actual.get(0).getDependencyType());
        assertEquals("Repo", actual.get(1).getDependencyType());
    }

    @Test
    void getDependenciesForApplication() {
        List<Dependency> actual = dependencyRepository.getDependenciesForApplication(1L, 1L);
        assertEquals(0, actual.size());
    }
}