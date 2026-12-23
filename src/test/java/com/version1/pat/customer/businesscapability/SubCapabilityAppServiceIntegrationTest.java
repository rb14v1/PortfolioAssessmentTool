package com.version1.pat.customer.businesscapability;


import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import javax.transaction.Transactional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class SubCapabilityAppServiceIntegrationTest {

    @Autowired
    private SubCapabilityAppService subCapabilityAppService;

    @Autowired
    private BusinessCapabilityService businessCapabilityService;

    @Autowired
    private BusinessCapabilityRepository businessCapabilityRepository;

    @Autowired
    private SubCapabilityRepository subCapabilityRepository;

    @Autowired
    private SubCapabilityAppRepository subCapabilityAppRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    private BusinessCapability businessCapability = new BusinessCapability();

    private SubCapability subCapability = new SubCapability();

    private Customer customer = new Customer();

    private Application application = new Application();

    private CapabilityDto capabilityDto = new CapabilityDto();

    @BeforeAll
    @Commit
    public void beforeSetup() {

        customer.setCustomerName("Project 3");
        customer = customerRepository.save(customer);

        capabilityDto.setId(1L);
        capabilityDto.setName("Test capability");
        capabilityDto.setDescription("Description");

        businessCapability.setName("Business Capability");
        businessCapability.setCustomer(customer);
        businessCapability = businessCapabilityRepository.save(businessCapability);

        subCapability.setId(2L);
        subCapability.setName("Sub1");
        subCapability.setDescription("Description");
        subCapability.setBusinessCapability(businessCapability);
        subCapability = subCapabilityRepository.save(subCapability);

        application.setId(3L);
        application.setName("App1");
        application = applicationRepository.save(application);

    }

    @Test
    public void linkSubCapabilitiesToApplicationsTest(){
        subCapabilityAppService.linkSubCapabilityToApp(application, subCapability,"comment", customer.getId(), businessCapability.getId());
        List<SubCapability> capability = businessCapabilityService.getSubCapabilitiesForApplication(businessCapability.getId(), application.getId());
        assertEquals(capability.isEmpty(), false);
    }


}
