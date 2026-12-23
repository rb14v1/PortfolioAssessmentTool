package com.version1.pat.customer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.version1.pat.customer.config.CustomerConfig;
import com.version1.pat.customer.config.CustomerConfigService;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.application.ApplicationToServer;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentRepository;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.dependency.DependencyRepository;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import com.version1.pat.customer.user.CustomerUserService;
import com.version1.pat.formatters.FieldFormattingService;
import com.version1.pat.util.AuthUtilsTest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CustomerServiceTest {

  @Mock
  private ApplicationRepository applicationRepository;

  @Mock
  private InfrastructureRepository infrastructureRepository;

  @Mock
  private DependencyRepository dependencyRepository;

  @Mock
  private ComponentRepository componentRepository;

  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private CustomerConfigService CustomerConfigService;

  @Mock
  private DocumentService documentService;

  @Mock
  private ModelMapper modelMapper;

  @Mock
  private FieldFormattingService fieldFormattingService;

  @Mock
  private CustomerUserService customerUserService;

  @InjectMocks
  private CustomerService customerService;

  private List<Customer> mockCustomers = new ArrayList<>();
  private List<ApplicationToServer> mockAppToServers = new ArrayList<>();
  private Customer mockCustomer = new Customer();
  private Customer mockCustomer1 = new Customer();
  private CustomerDto mockCustomerDto = new CustomerDto();

  @BeforeEach
  public void setUp() {
    mockCustomer.setId(15L);
    mockCustomer.setCustomerName("ESB");
    mockCustomer.setStatus("Review");
    mockCustomer.setComment("1 Week Notification");
    mockCustomers.add(mockCustomer);

    mockCustomer1.setId(16L);
    mockCustomer1.setCustomerName("cCal");
    mockCustomer1.setCarbonEmissions("{\"dataCenterEmissions\":[{\"instanceName\":\"VA1002S\",\"dataCenter\":\"Neptune\",\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":0}]}");

    Application application1 = new Application();
    application1.setName("TestApp1");
    Application application2 = new Application();
    application2.setName("TestApp2");

    Set<Application> applications = new HashSet<>();
    applications.add(application1);
    applications.add(application2);
    mockCustomer.setApplications(applications);

    AuditInfo auditInfo = new AuditInfo();
    auditInfo.setCreatedBy("Daniel Lilburn");
    auditInfo.setModifiedBy("Daniel Lilburn");
    auditInfo.setCreatedDate(LocalDateTime.MAX);
    mockCustomer.setAuditInfo(auditInfo);

    Dependency dependency = new Dependency();
    dependency.setId(1L);
    Set<Dependency> dependencies = new HashSet<>();
    dependencies.add(dependency);
    mockCustomer.setDependencies(dependencies);

    Component component = new Component();
    component.setId(1L);
    Set<Component> components = new HashSet<>();
    components.add(component);
    mockCustomer.setComponents(components);

    Infrastructure infrastructure = new Infrastructure();
    infrastructure.setId(1L);
    infrastructure.setServerType("TestServer1");
    infrastructure.setVmHost("node1");
    Set<Infrastructure> infrastructures = new HashSet<>();
    infrastructures.add(infrastructure);
    mockCustomer.setInfrastructures(infrastructures);

    CustomerConfig CustomerConfig = new CustomerConfig();
    CustomerConfig.setId(1L);
    Set<CustomerConfig> CustomerConfigs = new HashSet<>();
    CustomerConfigs.add(CustomerConfig);
    mockCustomer.setCustomerConfigs(CustomerConfigs);

    Document document = new Document();
    document.setId(1L);
    Set<Document> documents = new HashSet<>();
    documents.add(document);
    mockCustomer.setDocuments(documents);

    ApplicationToServer applicationToServer1 = new ApplicationToServer();
    applicationToServer1.setServerName("TestServer1");
    applicationToServer1.setServerHost("node1");
    applicationToServer1.setApplicationName("TestApp1");
    ApplicationToServer applicationToServer2 = new ApplicationToServer();
    applicationToServer2.setServerName("TestServer2");
    applicationToServer2.setServerHost("node2");
    applicationToServer2.setApplicationName("TestApp2");

    mockAppToServers.add(applicationToServer1);
    mockAppToServers.add(applicationToServer2);

    mockCustomerDto.setCustomerName("Dto Client Example");
    mockCustomerDto.setStatus("Pending");
    mockCustomerDto.setComment("1 Week Call Back");
  }

  @Test
  public void testGetAllLinkedCustomers() {
    when(customerRepository.getAllLinkedCustomers(AuthUtilsTest.EMAIL)).thenReturn(mockCustomers);

    List<Customer> actual = customerService.getAllLinkedCustomers(AuthUtilsTest.EMAIL);

    verify(customerRepository, times(1)).getAllLinkedCustomers(AuthUtilsTest.EMAIL);

    assertEquals(1, actual.size());
    assertEquals("ESB", actual.get(0).getCustomerName());
  }

  @Test
  public void testGetAllCustomers() {
    when(customerRepository.findAll()).thenReturn(mockCustomers);

    List<Customer> actual = customerService.getAllCustomers();

    verify(customerRepository, times(1)).findAll();

    assertEquals(1, actual.size());
    assertEquals("ESB", actual.get(0).getCustomerName());
  }

  @Test
  public void testGetCustomerById() {

    when(customerRepository.findById(15L)).thenReturn(Optional.of(mockCustomer));

    Customer actual = customerService.getCustomerById(15L);

    verify(customerRepository, times(1)).findById(15L);

    assertEquals("ESB", actual.getCustomerName());
    assertEquals("Review", actual.getStatus());
    assertEquals("1 Week Notification", actual.getComment());
    assertEquals(1, actual.getInfrastructures().size());
    assertEquals(1, actual.getCustomerConfigs().size());
    assertEquals(1, actual.getDependencies().size());
    assertEquals(1, actual.getComponents().size());
    assertEquals(1, actual.getDocuments().size());
  }

  @Test
  public void testCreateCustomer() {
    CustomerDto customerDto = new CustomerDto();
    customerDto.setCustomerName("Dto Client Example");
    customerDto.setComment("Comment");
    customerDto.setStatus("Testing");

    AuthUtilsTest.setupMock();

    Customer actual = customerService.addCustomer(customerDto);
    verify(customerRepository, times(1)).save(any());
    assertEquals("daniel.lilburn@version1.com", actual.getAuditInfo().getCreatedBy());
    assertEquals(actual.getAuditInfo().getCreatedDate(),
        actual.getAuditInfo().getLastModifiedDate());
  }

  @Test
  public void testUpdateCustomer() {

    AuthUtilsTest.setupMock();

    when(customerRepository.findById(15L)).thenReturn(Optional.of(mockCustomer));

    customerService.updateCustomer(mockCustomerDto, mockCustomer.getId());

    verify(customerRepository, times(1)).findById(mockCustomer.getId());
    verify(customerRepository, times(1)).save(any());
  }

  @Test
  public void testDeleteCustomer() {
    when(customerRepository.findById(15L)).thenReturn(Optional.of(mockCustomer));

    customerService.deleteCustomer(mockCustomer.getId());

    verify(documentService, times(1)).deleteDocuments(mockCustomer);
    verify(customerRepository, times(1)).deleteById(mockCustomer.getId());
  }

  @Test
  public void testUpdateCustomerWithCalculatedEmissions() {
    AuthUtilsTest.setupMock();

    String response = "{\"dataCenterEmissions\":[{\"instanceName\":\"VA1002S\",\"dataCenter\":\"Neptune\",\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":0}]}";

    assertNull(mockCustomer.getCarbonEmissions());
    customerService.updateCustomerWithCalculatedEmissions(response, mockCustomer);
    assertEquals(mockCustomer.getCarbonEmissions(), response);

  }

  @Test
  public void testGetCustomerByIdWithCarbonEmissions() {

    when(customerRepository.findById(16L)).thenReturn(Optional.of(mockCustomer1));

    Customer actual = customerService.getCustomerById(16L);

    verify(customerRepository, times(1)).findById(16L);

    assertEquals("cCal", actual.getCustomerName());
    assertEquals("{\"dataCenterEmissions\":[{\"instanceName\":\"VA1002S\",\"dataCenter\":\"Neptune\",\"operationalEmissions\":0,\"embodiedEmissions\":0,\"totalEmissions\":0}]}", actual.getCarbonEmissions());
  }
}