package com.version1.pat.customer.portfolio.infrastructure;

import com.version1.pat.boot.exception.ApiException;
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
import com.version1.pat.customer.portfolio.datacentre.DataCentre;
import com.version1.pat.customer.portfolio.datacentre.DataCentreRepository;
import com.version1.pat.customer.portfolio.dependency.Dependency;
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
public class InfrastructureServiceIntegrationTest {

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    @Autowired
    private InfrastructureService infrastructureService;

    @Autowired
    private InfrastructureController infrastructureController;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private ComponentRepository componentRepository;

    @Autowired
    private AppInfraRepository appInfraRepository;

    @Autowired
    private InfraCompRepository infraCompRepository;

    @Autowired
    private AppCompRepository appCompRepository;

    @Autowired
    private DataCentreRepository dataCentreRepository;

    @Autowired
    private DocumentRepository documentRepository;

    private Customer customer = new Customer();

    private Infrastructure infrastructure = new Infrastructure();
    private Infrastructure infrastructure1 = new Infrastructure();

    Infrastructure infrastructure2 = new Infrastructure();

    private Application application = new Application();

    private Component component = new Component();

    private AppInfra appInfra = new AppInfra();

    private InfraComp infraComp = new InfraComp();

    private AppComp appComp = new AppComp();

    private DataCentre dataCentre = new DataCentre();

    private Document doc = new Document();

    private List<DataCentre> dataCentres = new ArrayList<>();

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

        infrastructure.setName("Infra 3");
        infrastructure.setCustomer(customer);
        infrastructure.setMachineType("Physical");
        infrastructure.setAuditInfo(new AuditInfo());
        infrastructure.getAuditInfo().setCreatedBy("JB");
        infrastructure = infrastructureRepository.save(infrastructure);

        infrastructure1.setName("Infra 4");
        infrastructure1.setCustomer(customer);
        infrastructure1.setMachineType("Virtual");
        infrastructure1.setAuditInfo(new AuditInfo());
        infrastructure1.getAuditInfo().setCreatedBy("PM");
        infrastructure1 = infrastructureRepository.save(infrastructure1);

        infrastructure2.setName("Infra 5");
        infrastructure2.setMachineType("Physical");
        infrastructure2.setCustomer(customer);
        infrastructure2.setAuditInfo(new AuditInfo());
        infrastructure2.getAuditInfo().setCreatedBy("PM");
        infrastructure2 = infrastructureRepository.save(infrastructure2);

        application.setName("App 3");
        application.setCustomer(customer);
        application = applicationRepository.save(application);

        component.setComponentName("Comp 3");
        component.setCustomer(customer);
        component = componentRepository.save(component);

        appComp.setApplication(application);
        appComp.setComponent(component);
        appComp.setDescription("App Comp 1");
        appComp.setId(new AppCompId(application.getId(),component.getId()));
        appCompRepository.save(appComp);

        appInfra.setApplication(application);
        appInfra.setInfrastructure(infrastructure);
        appInfra.setDescription("App Infra linking");
        appInfra.setId(new AppInfraId(application.getId(), infrastructure.getId()));
        appInfraRepository.save(appInfra);

        infraComp.setInfrastructure(infrastructure);
        infraComp.setComponent(component);
        infraComp.setDescription("Infra Compo linking");
        infraComp.setId(new InfraCompId(component.getId(), infrastructure.getId()));
        infraCompRepository.save(infraComp);

        application.setInfrastructures(new HashSet<>(Arrays.asList(appInfra)));
        application.setComponents(new HashSet<>(Arrays.asList(appComp)));
        infrastructure.setApplications(new HashSet<>(Arrays.asList(appInfra)));
        infrastructure.setComponents(new HashSet<>(Arrays.asList(infraComp)));
        component.setInfrastructures(new HashSet<>(Arrays.asList(infraComp)));
        component.setApplications(new HashSet<>(Arrays.asList(appComp)));

        applicationRepository.save(application);
        infrastructureRepository.save(infrastructure);
        componentRepository.save(component);

        Dependency dependency = new Dependency();
        dependency.setCustomer(customer);

        dataCentre.setName("DataCentre1");
        dataCentre.setCustomer(customer);
        dataCentre = dataCentreRepository.save(dataCentre);
        dataCentres.add(dataCentre);

        customer.setInfrastructures(new HashSet<>(Arrays.asList(infrastructure1,infrastructure2,infrastructure)));
        customer.setApplications(new HashSet<>(Arrays.asList(application)));
        customer.setComponents(new HashSet<>(Arrays.asList(component)));
        customer.setDependencies(new HashSet<>(Arrays.asList(dependency)));
        customer.setDataCenters(new HashSet<>(dataCentres));
        customer.setDocuments(new HashSet<>(Arrays.asList(doc)));
        customer = customerRepository.save(customer);

    }

    @Test
    public void testDeleteInfrastructure() {
        infrastructureService.deleteInfrastructure(customer.getId(), infrastructure.getId());
        Optional infrastructureOptional = infrastructureRepository.findById(infrastructure.getId());
        assertEquals(infrastructureOptional.isEmpty(), true);
    }

    // Todo: Facing issue with changelog content size while testing with in-memory db
    @Test
    public void testSaveInfrastructure() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setName("UniqueServerName");
        dto.setHostId(infrastructure2.getId());
        dto.setCustomerId(customer.getId());
        AuthUtilsTest.setupMock();
        infrastructureService.saveList(Arrays.asList(dto));
        //List<Infrastructure> infrastructureList = infrastructureService.getInfrastructuresForCustomer(customer.getId());
        //assertTrue(infrastructureList.stream().anyMatch(infra -> infra.getName().equalsIgnoreCase("UniqueServerName")));
    }

    @Test
    public void testUpdateInfrastructure() {
        InfrastructureDto dto = new InfrastructureDto();
        String preSaveName = infrastructure.getName();
        String updatedName= "Updated Name";
        dto.setName(updatedName);
        dto.setId(infrastructure.getId());
        dto.setMachineType("Virtual");
        dto.setCustomerId(customer.getId());
        AuthUtilsTest.setupMock();
        infrastructureService.saveList(Arrays.asList(dto));

        Optional<Infrastructure> optionalInfrastructure = infrastructureRepository.findById(infrastructure.getId());

        assertNotEquals(preSaveName, optionalInfrastructure.get().getName());
        assertEquals(optionalInfrastructure.get().getName(), updatedName);
    }

    @Test
    public void testUpdateInfrastructureWithDataCentre() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setId(infrastructure.getId());
        dto.setMachineType("Physical");
        dto.setCustomerId(customer.getId());
        dto.setDataCentre(dataCentre);
        AuthUtilsTest.setupMock();
        infrastructureService.saveList(Arrays.asList(dto));

        assertEquals(customer.getDataCenters().contains(dataCentre), true);
        assertEquals(customer.getDataCenters().size(), 1);
        Optional<Infrastructure> optionalInfrastructure = infrastructureRepository.findById(infrastructure.getId());
        assertEquals(optionalInfrastructure.get().getDataCentre() != null, true);
        assertEquals(optionalInfrastructure.get().getDataCentre().getId(), dataCentre.getId());
    }

    @Test
    public void testUpdateInfrastructureWithNewDataCentre() {
        DataCentre centre = new DataCentre();
        centre.setCustomer(customer);
        centre.setName("New DataCentre");
        centre = dataCentreRepository.save(centre);
        dataCentres.add(centre);
        customer.setDataCenters(new HashSet<>(dataCentres));
        assertEquals(customer.getDataCenters().contains(centre), true);
        assertEquals(customer.getDataCenters().size(), 2);

        InfrastructureDto dto = new InfrastructureDto();
        dto.setId(infrastructure.getId());
        dto.setMachineType(infrastructure.getMachineType());
        dto.setCustomerId(customer.getId());
        dto.setDataCentre(centre);
        AuthUtilsTest.setupMock();
        infrastructureService.saveList(Arrays.asList(dto));

        Optional<Infrastructure> optionalInfrastructure = infrastructureRepository.findById(infrastructure.getId());
        assertEquals(optionalInfrastructure.get().getDataCentre() != null, true);
        assertEquals(optionalInfrastructure.get().getDataCentre().getId(), centre.getId());
    }

    @Test
    public void testSetInfrastructureHost() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setId(infrastructure.getId());
        dto.setMachineType("Virtual");
        dto.setHostId(infrastructure2.getId());
        dto.setCustomerId(customer.getId());
        AuthUtilsTest.setupMock();

        infrastructureService.saveList(Arrays.asList(dto));

        Optional<Infrastructure> optionalInfrastructure = infrastructureRepository.findById(infrastructure.getId());

        assertEquals(optionalInfrastructure.get().getHostId(), infrastructure2.getId());
        assertEquals(optionalInfrastructure.get().getHost().getId(), infrastructure2.getId());
    }
    @Test
    public void testLinkInfraToDataCentre() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setId(infrastructure2.getId());
        dto.setName("Updated Name 1");
        dto.setMachineType("Physical");
        dto.setCustomerId(customer.getId());
        dto.setDataCentreId(dataCentre.getId());
        AuthUtilsTest.setupMock();
        infrastructureService.saveList(Arrays.asList(dto));
        Optional<Infrastructure> optionalInfrastructure = infrastructureRepository.findById(infrastructure2.getId());
        assertEquals(optionalInfrastructure.get().getName(), dto.getName());
        assertEquals(optionalInfrastructure.get().getDataCentre().getId(), dataCentre.getId());
    }

    @Test
    public void testSaveInfrastructureForNonPhysical() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setName("Non physical infra");
        dto.setHostId(infrastructure1.getId());
        dto.setCustomerId(customer.getId());
        assertThrows(ApiException.class, () -> { infrastructureService.saveList(Arrays.asList(dto)); });
    }

    @Test
    public void testInfrastructureForResettingDataCentreToNull() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setId(infrastructure2.getId());
        dto.setName("Infra");
        dto.setMachineType("Physical");
        dto.setCustomerId(customer.getId());
        dto.setDataCentreId(dataCentre.getId());
        AuthUtilsTest.setupMock();
        infrastructureService.saveList(Arrays.asList(dto));
        Optional<Infrastructure> optionalInfrastructure = infrastructureRepository.findById(infrastructure2.getId());
        assertEquals(optionalInfrastructure.get().getName(), dto.getName());
        assertEquals(optionalInfrastructure.get().getDataCentre().getId(), dataCentre.getId());

        assertTrue(infrastructure2.getDataCentre() != null);
        assertEquals(infrastructure2.getName(), dto.getName());
        InfrastructureDto dto1 = new InfrastructureDto();
        dto1.setId(infrastructure2.getId());
        dto1.setName("Updated Infra");
        dto1.setMachineType("Virtual");
        dto1.setCustomerId(customer.getId());
        dto1.setDataCentreId(null);
        AuthUtilsTest.setupMock();
        infrastructureService.saveList(Arrays.asList(dto1));
        Optional<Infrastructure> optionalInfra = infrastructureRepository.findById(infrastructure2.getId());
        assertEquals(optionalInfra.get().getName(), dto1.getName());
        assertNull(optionalInfra.get().getDataCentre());
    }

    @Test
    public void testUpdateInfrastructureWithErredRecord() {
        InfrastructureDto erredDto = new InfrastructureDto();
        erredDto.setId(infrastructure1.getId());
        erredDto.setName("New-Infra");
        erredDto.setComments("Updated-Infra-record");
        erredDto.setCustomerId(customer.getId());
        erredDto.setDocumentId(doc.getId());
        erredDto.setOperatingSystem("1234567");
        erredDto.setSupportStatus("1234567");

        InfrastructureDto validDto = new InfrastructureDto();
        validDto.setId(infrastructure2.getId());
        validDto.setName("New-Infra-1");
        validDto.setComments("Updated-Infra-record-1");
        validDto.setCustomerId(customer.getId());
        validDto.setDocumentId(doc.getId());

        AuthUtilsTest.setupMock();
        assertEquals(infrastructure1.getName(),"Infra 4");
        assertEquals(infrastructure2.getName(),"Infra 5");
        assertNull(infrastructure2.getComments());
        assertNull(infrastructure1.getComments());

        infrastructureController.save(customer.getId(), Arrays.asList(erredDto,validDto));

        assertEquals(infrastructure2.getName(), validDto.getName());
        assertEquals(infrastructure2.getComments(), validDto.getComments());
        assertNull(infrastructure1.getComments());
        assertEquals(infrastructure1.getName(), "Infra 4");
    }

    @Test
    public void testSaveInfrastructureWithErredDto() {
        InfrastructureDto erredDto = new InfrastructureDto();
        erredDto.setName("UniqueServerName");
        erredDto.setCustomerId(customer.getId());
        erredDto.setDocumentId(doc.getId());
        erredDto.setOperatingSystem("1234567");
        erredDto.setSupportStatus("1234567");

        AuthUtilsTest.setupMock();
        ResponseEntity<Object> response = infrastructureController.save(customer.getId(), Arrays.asList(erredDto));
        assertEquals(response.getStatusCode(), HttpStatus.MULTI_STATUS);
        assertEquals(response.getStatusCodeValue(),207);
    }

}
