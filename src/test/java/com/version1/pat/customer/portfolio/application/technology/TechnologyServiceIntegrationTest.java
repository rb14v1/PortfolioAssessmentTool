package com.version1.pat.customer.portfolio.application.technology;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.businesscapability.*;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.application.ApplicationService;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentRepository;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompId;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompRepository;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraRepository;
import com.version1.pat.customer.portfolio.rules.ApplicationRules;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import javax.transaction.Transactional;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class TechnologyServiceIntegrationTest {

    @Autowired
    private TechnologyService technologyService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private SubCapabilityRepository subCapabilityRepository;

    @Autowired
    private SubCapabilityAppRepository subCapabilityAppRepository;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private BusinessCapabilityService capabilityService;

    @Autowired
    private ApplicationRules applicationRules;

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    @Autowired
    private ComponentRepository componentRepository;

    @Autowired
    private BusinessCapabilityRepository businessCapabilityRepository;

    @Autowired
    private AppCompRepository appCompRepository;

    @Autowired
    private AppInfraRepository appInfraRepository;

    private Application application = new Application();

    private Application application1 = new Application();

    private Infrastructure infrastructure = new Infrastructure();

    private Component component = new Component();

    private AppInfra appInfra = new AppInfra();

    private AppComp appComp = new AppComp();

    private SubCapability subCapability = new SubCapability();
    private SubCapability subCapability1 = new SubCapability();

    private SubCapabilityApp subCapabilityApp = new SubCapabilityApp();
    private SubCapabilityApp subCapabilityApp1 = new SubCapabilityApp();

    private BusinessCapability businessCapability = new BusinessCapability();

    private Customer customer = new Customer();

    @BeforeAll
    @Commit
    public void beforeSetup() {

        customer.setCustomerName("Tech");
        customer = customerRepository.save(customer);

        application.setName("AppTech1");
        application.setComments("comments");
        application.setCustomer(customer);
        application = applicationRepository.save(application);

        infrastructure.setId(2l);
        infrastructure.setName("Infra 1");
        infrastructure.setCustomer(customer);
        infrastructure = infrastructureRepository.save(infrastructure);

        component.setId(2l);
        component.setComponentName("Comp 1");
        component.setCustomer(customer);
        component.setHealthRAGDerived("Amber");
        component = componentRepository.save(component);

        application1.setName("AppTech2");
        application1.setComments("comment2");
        application1.setCustomer(customer);
        application1 = applicationRepository.save(application1);

        businessCapability.setName("Business 1");
        businessCapability.setCustomer(customer);
        businessCapability.setId(1L);
        businessCapability = businessCapabilityRepository.save(businessCapability);

        subCapability.setId(1L);
        subCapability.setName("Sub1");
        subCapability.setBusinessCapability(businessCapability);
        subCapability = subCapabilityRepository.save(subCapability);

        businessCapability.setSubCapabilities(new HashSet<>(Arrays.asList(subCapability)));

        subCapabilityApp.setComments("test");
        subCapabilityApp.setSubCapability(subCapability);
        subCapabilityApp.setApplication(application);
        subCapabilityApp.setSubCapabilityAppId(new SubCapabilityAppId(application.getId(), subCapability.getId()));
        subCapabilityApp = subCapabilityAppRepository.save(subCapabilityApp);

        subCapability1.setId(2L);
        subCapability1.setName("Sub2");
        subCapability1.setBusinessCapability(businessCapability);
        subCapability1 = subCapabilityRepository.save(subCapability1);

        businessCapability.setSubCapabilities(new HashSet<>(Arrays.asList(subCapability1)));

        subCapabilityApp1.setComments("test1");
        subCapabilityApp1.setSubCapability(subCapability1);
        subCapabilityApp1.setApplication(application1);
        subCapabilityApp1.setSubCapabilityAppId(new SubCapabilityAppId(application1.getId(), subCapability1.getId()));
        subCapabilityApp1 = subCapabilityAppRepository.save(subCapabilityApp1);

        appComp.setApplication(application1);
        appComp.setComponent(component);
        appComp.setDescription("App Comp 1");
        appComp.setId(new AppCompId(application.getId(),component.getId()));
        appCompRepository.save(appComp);

        appInfra.setApplication(application1);
        appInfra.setInfrastructure(infrastructure);
        appInfra.setDescription("App Infra 1");
        appInfra.setId(new AppInfraId(application.getId(), infrastructure.getId()));
        appInfraRepository.save(appInfra);

        application1.setInfrastructures(new HashSet<>(Arrays.asList(appInfra)));
        application1.setComponents(new HashSet<>(Arrays.asList(appComp)));
        infrastructure.setApplications(new HashSet<>(Arrays.asList(appInfra)));
        component.setApplications(new HashSet<>(Arrays.asList(appComp)));
        application1.setSubCapabilities(new HashSet<>(Arrays.asList(subCapabilityApp1)));
        subCapability1.setApplications(new HashSet<>(Arrays.asList(subCapabilityApp1)));
        application.setSubCapabilities(new HashSet<>(Arrays.asList(subCapabilityApp)));
        subCapability.setApplications(new HashSet<>(Arrays.asList(subCapabilityApp)));

        customer.setApplications(new HashSet<>(Arrays.asList(application,application1)));

    }

    @Test
    @Order(1)
    @Commit
    public void saveTechnologiesTest(){

        TechnologyDto dto = new TechnologyDto();
        dto.setApplicationId(application.getId());
        dto.setName("Ionic Framework");
        dto.setVersion("6");

        TechnologyDto dto1 = new TechnologyDto();
        dto1.setApplicationId(application1.getId());
        dto1.setName("Eclipse Temurin");
        dto1.setVersion("17");

        assertNull(application.getTechnologies());
        assertNull(application1.getTechnologies());
        technologyService.saveTechnologies(customer.getId(), Arrays.asList(dto,dto1));

        Optional<Application> optionalApplication = applicationRepository.findById(application.getId());
        assertNotNull(optionalApplication.get().getTechnologies());
        assertEquals(optionalApplication.get().getTechnologies().size(), 1);
        assertEquals(optionalApplication.get().getTechnologies().stream().anyMatch(technology -> technology.getName().equalsIgnoreCase(dto.getName())),true);
        assertEquals(optionalApplication.get().getTechnologies().stream().anyMatch(technology -> technology.getApplication().getId().equals(dto.getApplicationId())),true);
        assertEquals(optionalApplication.get().getTechnologies().stream().anyMatch(technology -> technology.getHealthRagDerived().equalsIgnoreCase("Red")),true);
        assertEquals(optionalApplication.get().getTechnologies().stream().anyMatch(technology -> technology.getSupportStatus().equalsIgnoreCase("Out Of Support")),true);
        assertEquals(optionalApplication.get().getHealthRAGDerived(), "Red");
        assertEquals(optionalApplication.get().getSubCapabilities().stream().anyMatch(capabilityApp -> capabilityApp.getSubCapability().getHealthRAG().equals("Red")), true);

        Optional<Application> optionalApplication1 = applicationRepository.findById(application1.getId());
        assertNotNull(optionalApplication1.get().getTechnologies());
        assertEquals(optionalApplication.get().getTechnologies().size(), 1);
        assertEquals(optionalApplication1.get().getTechnologies().stream().anyMatch(technology -> technology.getName().equalsIgnoreCase(dto1.getName())),true);
        assertEquals(optionalApplication1.get().getTechnologies().stream().anyMatch(technology -> technology.getApplication().getId().equals(dto1.getApplicationId())),true);
        assertEquals(optionalApplication1.get().getTechnologies().stream().anyMatch(technology -> technology.getHealthRagDerived().equalsIgnoreCase("Green")),true);
        assertEquals(optionalApplication1.get().getTechnologies().stream().anyMatch(technology -> technology.getSupportStatus().equalsIgnoreCase("Mainstream")),true);
        assertEquals(optionalApplication1.get().getHealthRAGDerived(), "Amber");
        assertEquals(optionalApplication1.get().getSubCapabilities().stream().anyMatch(capabilityApp -> capabilityApp.getSubCapability().getHealthRAG().equals("Amber")), true);
    }

    @Test
    @Order(2)
    @Commit
    public void getTechnologiesForApplicationTest(){

        List<Technology> list1 = technologyService.getTechnologiesForApplication(customer.getId(), application.getId());
        assertEquals(list1.size(), 1);
        assertEquals(list1.get(0).getApplication().getId().equals(application.getId()), true);

        List<Technology> list2 = technologyService.getTechnologiesForApplication(customer.getId(), application1.getId());
        assertEquals(list2.size(), 1);
        assertEquals(list2.get(0).getApplication().getId().equals(application1.getId()), true);

    }

    @Test
    @Order(3)
    @Commit
    public void saveInvalidTechnologiesTest(){

        Optional<Application> optionalApplication = applicationRepository.findById(application.getId());
        assertEquals(optionalApplication.get().getTechnologies().size(), 1);

        TechnologyDto dto = new TechnologyDto();
        dto.setApplicationId(application.getId());
        dto.setName("123456");
        dto.setVersion("007");

        technologyService.saveTechnologies(customer.getId(), Arrays.asList(dto));

        Optional<Application> optionalApplication1 = applicationRepository.findById(application.getId());
        assertEquals(optionalApplication1.get().getTechnologies().size(), 1);

        List<Technology> list1 = technologyService.getTechnologiesForApplication(customer.getId(), application.getId());
        assertEquals(list1.size(), 1);

    }
}
