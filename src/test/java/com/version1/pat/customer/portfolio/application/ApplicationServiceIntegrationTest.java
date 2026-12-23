package com.version1.pat.customer.portfolio.application;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.businesscapability.*;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentRepository;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.portfolio.application.technology.Technology;
import com.version1.pat.customer.portfolio.application.technology.TechnologyRepository;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentRepository;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.dependency.DependencyRepository;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompId;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompRepository;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraRepository;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompId;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompRepository;
import com.version1.pat.util.AuthUtilsTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import javax.transaction.Transactional;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
public class ApplicationServiceIntegrationTest {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private ApplicationController applicationController;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    @Autowired
    private ComponentRepository componentRepository;

    @Autowired
    private DependencyRepository dependencyRepository;

    @Autowired
    private AppCompRepository appCompRepository;

    @Autowired
    private AppInfraRepository appInfraRepository;

    @Autowired
    private InfraCompRepository infraCompRepository;

    @Autowired
    private BusinessCapabilityRepository businessCapabilityRepository;

    @Autowired
    private SubCapabilityAppRepository subCapabilityAppRepository;

    @Autowired
    private SubCapabilityRepository subCapabilityRepository;

    @Autowired
    private TechnologyRepository technologyRepository;

    private Customer customer = new Customer();

    private Application application = new Application();
    private Application application1 = new Application();

    private Infrastructure infrastructure = new Infrastructure();

    private Component component = new Component();

    private Dependency dependency = new Dependency();

    private Technology technology = new Technology();

    private AppInfra appInfra = new AppInfra();

    private AppComp appComp = new AppComp();

    private InfraComp infraComp = new InfraComp();

    private Document doc = new Document();

    private BusinessCapability businessCapability = new BusinessCapability();

    private SubCapability subCapability = new SubCapability();

    private SubCapabilityApp subCapabilityApp = new SubCapabilityApp();


    @BeforeEach
    public void beforeSetup() {

        customer.setCustomerName("new Customer");
        customer = customerRepository.save(customer);

        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        doc.setDocumentName("Doc1");
        doc.setAuditInfo(auditInfo);
        doc.setDocumentType(DocumentType.AZURE_MIGRATE.getType());
        doc.setCustomer(customer);
        doc = documentRepository.save(doc);

        application.setId(2l);
        application.setName("App 1");
        application.setCustomer(customer);
        application.setAuditInfo(new AuditInfo());
        application.setRto("Zero");
        application.setRpo("Zero");
        application.setAvailabilitySLA("active-active");
        application = applicationRepository.save(application);

        technology.setApplication(application);
        technology.setName("React");
        technology.setVersion("18.2");
        technology = technologyRepository.save(technology);

        application.setTechnologies(new HashSet<>(Arrays.asList(technology)));

        application1.setName("App 2");
        application1.setCustomer(customer);
        application1.setAuditInfo(new AuditInfo());
        application1 = applicationRepository.save(application1);

        infrastructure.setId(2l);
        infrastructure.setName("Infra 1");
        infrastructure.setCustomer(customer);
        infrastructure = infrastructureRepository.save(infrastructure);

        component.setId(2l);
        component.setComponentName("Comp 1");
        component.setCustomer(customer);
        component = componentRepository.save(component);

        dependency.setId(2l);
        dependency.setCustomer(customer);
        dependency.setApplication(application);
        dependency = dependencyRepository.save(dependency);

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

        application.setSubCapabilities(new HashSet<>(Arrays.asList(subCapabilityApp)));
        subCapability.setApplications(new HashSet<>(Arrays.asList(subCapabilityApp)));

        application.setDependencies(new HashSet<>(Arrays.asList(dependency)));

        appComp.setApplication(application);
        appComp.setComponent(component);
        appComp.setDescription("App Comp 1");
        appComp.setId(new AppCompId(application.getId(),component.getId()));
        appCompRepository.save(appComp);

        appInfra.setApplication(application);
        appInfra.setInfrastructure(infrastructure);
        appInfra.setDescription("App Infra 1");
        appInfra.setId(new AppInfraId(application.getId(), infrastructure.getId()));
        appInfraRepository.save(appInfra);

        infraComp.setComponent(component);
        infraComp.setInfrastructure(infrastructure);
        infraComp.setDescription("Infra Comp 2");
        infraComp.setId(new InfraCompId(component.getId(), infrastructure.getId()));
        infraCompRepository.save(infraComp);

        application.setInfrastructures(new HashSet<>(Arrays.asList(appInfra)));
        application.setComponents(new HashSet<>(Arrays.asList(appComp)));
        infrastructure.setApplications(new HashSet<>(Arrays.asList(appInfra)));
        infrastructure.setComponents(new HashSet<>(Arrays.asList(infraComp)));

        applicationRepository.save(application);
        infrastructureRepository.save(infrastructure);

        customer.setApplications(new HashSet<>(Arrays.asList(application,application1)));
        customer.setInfrastructures(new HashSet<>(Arrays.asList(infrastructure)));
        customer.setComponents(new HashSet<>(Arrays.asList(component)));
        customer.setDependencies(new HashSet<>(Arrays.asList(dependency)));
        customer.setDataCenters(new HashSet<>(Arrays.asList()));
        customer.setDocuments(new HashSet<>(Arrays.asList(doc)));
    }

    @Test
    public void testDeleteApplication() {
        applicationService.deleteApplication(customer.getId(), application.getId());
        Optional applicationOptional = applicationRepository.findById(application.getId());
        assertEquals(applicationOptional.isEmpty(), true);
    }

    @Test
    public void testGetApplicationsForSubCapability() {
        List<Application> linkedApplications = applicationService.getApplicationsForSubCapability(customer.getId(), subCapability.getId());
        assertEquals(linkedApplications.isEmpty(), false);
    }

    @Test
    public void testGetUnlinkedApplicationsForSubCapability() {
        List<Application> unlinkedApplications = applicationService.getUnlinkedApplicationsForSubCapability(customer.getId(), subCapability.getId());
        assertEquals(unlinkedApplications.isEmpty(), false);
        assertEquals(unlinkedApplications.size(), 1);
        assertEquals(unlinkedApplications.get(0).getName(), application1.getName());
    }

    @Test
    public void testGetApplicationsForCustomer() {
        List<ApplicationDto> applicationDtos = applicationService.getApplicationsForCustomer(customer.getId());
        assertEquals(applicationDtos.isEmpty(), false);
        assertEquals(applicationDtos.get(0).getLinkedBusinessCapNames().size(), 1);
        assertEquals(applicationDtos.get(0).getLinkedSubCapNames().size(), 1);
        assertEquals(applicationDtos.get(0).getLinkedBusinessCapNames().contains("Business 1"), true);
        assertEquals(applicationDtos.get(0).getLinkedSubCapNames().contains("Sub1"), true);
        assertEquals(applicationDtos.get(0).getRto(), "Zero");
        assertEquals(applicationDtos.get(0).getRpo(), "Zero");
        assertEquals(applicationDtos.get(0).getAvailabilitySLA(), "active-active");
        assertEquals(applicationDtos.get(0).getTechnologies().size(), 1);
        assertTrue(applicationDtos.get(0).getTechnologies().contains(technology));
    }

    @Test
    public void testUpdateApplicationWithErredRecords() {
        assertNotNull(customer.getApplications());

        List<ApplicationDto> erredList = new ArrayList<>();
        ApplicationDto erredDto = new ApplicationDto();
        erredDto.setId(application.getId());
        erredDto.setName("Test AppDto");
        erredDto.setV1Ref("12345678");
        erredDto.setEnvironment("12345678");
        erredDto.setDocumentId(doc.getId());
        erredList.add(erredDto);

        ApplicationDto validDto = new ApplicationDto();
        validDto.setId(application1.getId());
        validDto.setName("Alpha");
        validDto.setComments("new comments");
        validDto.setDocumentId(doc.getId());
        erredList.add(validDto);

        AuthUtilsTest.setupMock();
        assertEquals(customer.getApplications().size(), 2);
        assertEquals(application.getName(), "App 1");
        assertEquals(application1.getName(), "App 2");
        assertNull(application1.getComments());

        ResponseEntity<Object> response = applicationController.save(customer.getId(), erredList);

        assertEquals(response.getStatusCode(), HttpStatus.MULTI_STATUS);
        assertEquals(response.getStatusCodeValue(),207);
        assertEquals(application.getName(), "App 1");
        assertEquals(application1.getName(), "Alpha");
        assertEquals(application1.getComments(), "new comments");

    }

    @Test
    public void testSaveApplicationWithCleanRecords() {
        List<ApplicationDto> applicationDtos = new ArrayList<>();
        ApplicationDto validDto = new ApplicationDto();
        validDto.setName("Test AppDto");
        validDto.setDocumentId(doc.getId());
        applicationDtos.add(validDto);
        AuthUtilsTest.setupMock();

        ResponseEntity<Object> response = applicationController.save(customer.getId(), applicationDtos);

        assertEquals(response.getStatusCode(), HttpStatus.NO_CONTENT);
    }
}
