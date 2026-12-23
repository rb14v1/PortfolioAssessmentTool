package com.version1.pat.customer.portfolio.component;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentRepository;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.dependency.DependencyRepository;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import com.version1.pat.util.AuthUtilsTest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import javax.transaction.Transactional;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class ComponentServiceIntegrationTest {

    @Autowired
    private ComponentService componentService;

    @Autowired
    private ComponentRepository componentRepository;

    @Autowired
    private ComponentController componentController;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    @Autowired
    private DependencyRepository dependencyRepository;

    @Autowired
    private DocumentRepository documentRepository;

    private Customer customer = new Customer();

    private Component component = new Component();
    private Component component1 = new Component();

    private Application application = new Application();

    private Infrastructure infrastructure = new Infrastructure();

    private Dependency dependency = new Dependency();

    private Document doc = new Document();

    private ComponentDto componentDto = new ComponentDto();

    @BeforeEach
    public void beforeEach() {
        component.setAuditInfo(new AuditInfo());
        component.getAuditInfo().setCreatedBy("JB");
    }

    @BeforeAll
    @Commit
    public void beforeSetup() {

        customer.setCustomerName("Project c");
        customer = customerRepository.save(customer);
    }

    @Test
    @Order(1)
    @Commit
    public void saveComponentTest(){
        component.setComponentName("component 1");
        component.setCustomer(customer);
        component.setComments("Test");
        component = componentRepository.save(component);
        Optional<Component> optionalComponent = componentRepository.findById(component.getId());
        assertEquals(optionalComponent.get().getId(), component.getId());
    }

    @Test
    @Order(2)
    public void deleteComponentTest(){
        componentService.deleteComponent(customer.getId(), component.getId());
        Optional<Component> optionalComponent = componentRepository.findById(component.getId());
        assertEquals(optionalComponent.isEmpty(), true);
    }

    @Test
    public void testUpdateComponentsWithErredRecords() {
        entitySetup();
        List<ComponentDto> dtoList = new ArrayList<>();
        ComponentDto erredDto = new ComponentDto();
        erredDto.setId(component.getId());
        erredDto.setComponentName("New_component");
        erredDto.setV1Ref("123456");
        erredDto.setComponentTechnology("123456");
        erredDto.setDocumentId(doc.getId());
        erredDto.setCustomerId(customer.getId());
        dtoList.add(erredDto);

        ComponentDto validDto = new ComponentDto();
        validDto.setId(component1.getId());
        validDto.setComponentName("updated_name");
        validDto.setComments("updated_comments");
        validDto.setDocumentId(doc.getId());
        validDto.setCustomerId(customer.getId());
        dtoList.add(validDto);

        assertEquals(component.getComponentName(), "Comp 1");
        assertEquals(component1.getComponentName(), "New Comp");
        AuthUtilsTest.setupMock();

        ResponseEntity<Object> response = componentController.save(customer.getId(), dtoList);

        assertEquals(response.getStatusCode(), HttpStatus.MULTI_STATUS);
        assertEquals(response.getStatusCodeValue(),207);
        assertEquals(component.getComponentName(), "Comp 1");
        assertEquals(component1.getComponentName(), validDto.getComponentName());
        assertEquals(component1.getComments(), validDto.getComments());

    }

    public void entitySetup() {
        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Test user");
        auditInfo.setModifiedBy("Test user1");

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

        infrastructure.setId(2l);
        infrastructure.setName("Infra 1");
        infrastructure.setCustomer(customer);
        infrastructure = infrastructureRepository.save(infrastructure);

        component.setId(2l);
        component.setComponentName("Comp 1");
        component.setCustomer(customer);
        component.setAuditInfo(auditInfo);
        component = componentRepository.save(component);

        component1.setComponentName("New Comp");
        component1.setComments("Added");
        component1.setCustomer(customer);
        component1.setAuditInfo(auditInfo);
        component1 = componentRepository.save(component1);

        dependency.setId(2l);
        dependency.setCustomer(customer);
        dependency.setApplication(application);
        dependency = dependencyRepository.save(dependency);

        customer.setApplications(new HashSet<>(Arrays.asList(application)));
        customer.setInfrastructures(new HashSet<>(Arrays.asList(infrastructure)));
        customer.setComponents(new HashSet<>(Arrays.asList(component,component1)));
        customer.setDependencies(new HashSet<>(Arrays.asList(dependency)));
        customer.setDataCenters(new HashSet<>(Arrays.asList()));
        customer.setDocuments(new HashSet<>(Arrays.asList(doc)));
        customer.setAuditInfo(auditInfo);
    }
}
