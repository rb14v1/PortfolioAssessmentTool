package com.version1.pat.customer.portfolio.dependency;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentRepository;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentRepository;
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

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class DependencyServiceIntegrationTest {

    @Autowired
    private DependencyService dependencyService;

    @Autowired
    private DependencyRepository dependencyRepository;

    @Autowired
    private DependencyController dependencyController;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    @Autowired
    private ComponentRepository componentRepository;

    @Autowired
    private DocumentRepository documentRepository;

    private Customer customer = new Customer();

    private Component component = new Component();

    private Application application = new Application();

    private Infrastructure infrastructure = new Infrastructure();

    private Dependency dependency = new Dependency();
    private Dependency dependency1 = new Dependency();

    private Document doc = new Document();

    @BeforeEach
    public void beforeEach() {
        dependency.setAuditInfo(new AuditInfo());
        dependency.getAuditInfo().setCreatedBy("JB");
    }

    @BeforeAll
    @Commit
    public void beforeSetup() {

        customer.setCustomerName("Project d");
        customer = customerRepository.save(customer);

    }

    @Test
    @Order(1)
    @Commit
    public void saveComponentTest(){
        dependency.setCustomer(customer);
        dependency.setComments("Delete dependency");
        dependency = dependencyRepository.save(dependency);
        Optional<Dependency> optionalDependency = dependencyRepository.findById(dependency.getId());
        assertEquals(optionalDependency.get().getId(), dependency.getId());
    }

    @Test
    @Order(2)
    public void deleteComponentTest(){
        dependencyService.deleteDependency(customer.getId(), dependency.getId());
        Optional<Dependency> optionalDependency = dependencyRepository.findById(dependency.getId());
        assertEquals(optionalDependency.isEmpty(), true);
    }

    @Test
    public void testUpdateDependenciesWithErredRecords() {
        entitySetup();
        List<DependencyDto> dtoList = new ArrayList<>();
        DependencyDto erredDto = new DependencyDto();
        erredDto.setId(dependency.getId());
        erredDto.setDependentOn("updated_dep1");
        erredDto.setV1Ref("123456");
        erredDto.setDependencyTechnology("123456");
        erredDto.setDocumentId(doc.getId());
        erredDto.setCustomerId(customer.getId());
        dtoList.add(erredDto);

        DependencyDto validDto = new DependencyDto();
        validDto.setId(dependency1.getId());
        validDto.setDependentOn("updated_dep2");
        validDto.setComments("updated_dep2_comments");
        validDto.setDocumentId(doc.getId());
        validDto.setCustomerId(customer.getId());
        dtoList.add(validDto);

        assertEquals(dependency.getDependentOn(), "Dep1");
        assertEquals(dependency1.getDependentOn(), "Dep2");
        assertNull(dependency1.getComments());
        AuthUtilsTest.setupMock();

        ResponseEntity<Object> response = dependencyController.save(customer.getId(), dtoList);

        assertEquals(response.getStatusCode(), HttpStatus.MULTI_STATUS);
        assertEquals(response.getStatusCodeValue(),207);
        assertEquals(dependency.getDependentOn(), "Dep1");
        assertEquals(dependency1.getDependentOn(), validDto.getDependentOn());
        assertNotNull(dependency1.getComments());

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

        dependency.setId(2l);
        dependency.setDependentOn("Dep1");
        dependency.setComments("Dep1 comments");
        dependency.setCustomer(customer);
        dependency.setAuditInfo(auditInfo);
        dependency = dependencyRepository.save(dependency);

        dependency1.setDependentOn("Dep2");
        dependency1.setCustomer(customer);
        dependency1.setAuditInfo(auditInfo);
        dependency1 = dependencyRepository.save(dependency1);

        customer.setApplications(new HashSet<>(Arrays.asList(application)));
        customer.setInfrastructures(new HashSet<>(Arrays.asList(infrastructure)));
        customer.setComponents(new HashSet<>(Arrays.asList(component)));
        customer.setDependencies(new HashSet<>(Arrays.asList(dependency,dependency1)));
        customer.setDataCenters(new HashSet<>(Arrays.asList()));
        customer.setDocuments(new HashSet<>(Arrays.asList(doc)));
        customer.setAuditInfo(auditInfo);
    }
}
