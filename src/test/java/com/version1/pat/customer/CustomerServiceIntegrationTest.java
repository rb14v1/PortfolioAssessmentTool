package com.version1.pat.customer;

import com.version1.pat.customer.businesscapability.*;
import com.version1.pat.customer.migration.Migration;
import com.version1.pat.customer.migration.MigrationRepository;
import com.version1.pat.customer.migration.wave.MigrationWave;
import com.version1.pat.customer.migration.wave.MigrationWaveRepository;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecord;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecordRepository;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecordTest;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;

import java.util.*;

import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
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
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompId;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompRepository;
import com.version1.pat.util.AuthUtilsTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class CustomerServiceIntegrationTest {

  @Autowired
  private CustomerService customerService;

  @Autowired
  private CustomerRepository customerRepository;

  private Customer customer = new Customer();
  private Project mockProject = new Project();
  private Migration mockMigration = new Migration();
  private MigrationWave mockMigrationWave = new MigrationWave();
  private MigrationRecord mockMigrationRecord;

  private Customer customer1 = new Customer();
  @Autowired
  private MigrationRepository migrationRepository;
  @Autowired
  private MigrationWaveRepository migrationWaveRepository;

  @Autowired
  private ApplicationRepository applicationRepository;

  @Autowired
  private InfrastructureRepository infrastructureRepository;

  @Autowired
  private ComponentRepository componentRepository;

  @Autowired
  private BusinessCapabilityRepository businessCapabilityRepository;

  @Autowired
  private SubCapabilityRepository subCapabilityRepository;

  @Autowired
  private MigrationRecordRepository migrationRecordRepository;

  @Autowired
  private AppCompRepository appCompRepository;

  @Autowired
  private AppInfraRepository appInfraRepository;

  @Autowired
  private InfraCompRepository infraCompRepository;

  @Autowired
  private SubCapabilityAppRepository subCapabilityAppRepository;

  @BeforeAll
  @Commit
  public void beforeSetup() {

    customer.setCustomerName("Project Customer");
    customer.setTargetCloud("Azure");
    mockProject.setAtlasProjectCode(89471285);
    mockProject.setAtlasProjectName("AWS Migration Project");
    mockProject.setType(ProjectType.MIGRATION);
    mockMigrationRecord = MigrationRecordTest.getMockMigrationRecord();
    Set<MigrationRecord> migrationRecordsSet = new HashSet<>();
    migrationRecordsSet.add(mockMigrationRecord);
    mockMigrationWave.setName("test");
    mockMigrationWave.setStatus(MigrationStatus.NOT_STARTED);
    mockMigrationWave.setMigration(mockMigration);
    Set<Project> projectsSet = new HashSet<>();
    projectsSet.add(mockProject);
    customer = customerRepository.save(customer);
    mockProject.setCustomer(customer);
    mockMigration.setProject(mockProject);
    migrationRepository.save(mockMigration);
    mockMigration.setWaves(Arrays.asList(mockMigrationWave));
    migrationWaveRepository.save(mockMigrationWave);
  }

  @Test
  public void  testSaveCustomer() {
    CustomerDto customerDto = new CustomerDto();
    customerDto.setCustomerName("Customer");
    customerDto.setComment("test customer");

    AuthUtilsTest.setupMock();

    Customer customer1 = customerService.addCustomer(customerDto);
    assertEquals(customer1.getCustomerName(), customerDto.getCustomerName());

    List<Customer> customerList = customerService.getAllLinkedCustomers("daniel.lilburn@version1.com");
    assertEquals(customerList.isEmpty(), false);
  }

//  @Test
//  public void testCustomerEagerGetById() {
//    CustomerDto customerDto = customerService.getCustomerDto(1L);
//    assertEquals(customerDto.getDependencies().getRecords().size(), 0);
//    assertEquals(customerDto.getApplications().getRecords().size(), 0);
//    assertEquals(customerDto.getComponents().getRecords().size(), 0);
//    assertEquals(customerDto.getInfrastructures().getRecords().size(), 0);
//  }

  @Test
  @Transactional
  public void testDeleteCustomer() {
    customerService.deleteCustomer(customer.getId());
    Optional customerOptional = customerRepository.findById(customer.getId());
    assertEquals(customerOptional.isEmpty(), true);
    Optional migrationOptional = migrationRepository.findById(mockMigration.getId());
    assertEquals(migrationOptional.isEmpty(), true);
    Optional migrationWaveoptional = migrationWaveRepository.findById(mockMigrationWave.getId());
    assertEquals(migrationWaveoptional.isEmpty(), true);
  }

  @Test
  public void testTargetCloudCustomer() {
    Optional<Customer> customerOptional = customerRepository.findById(customer.getId());
    assertEquals(customerOptional.get().getTargetCloud(), customer.getTargetCloud());
  }

  @Test
  public void testCustomerDeleteWithProperPayload () {
    Customer customer1 = getEntireCustomerPayload();
    assertEquals(customer1.getCustomerName(), customer1.getCustomerName());
    assertEquals(customer1.getInfrastructures().size(), 1);
    assertTrue(customer1.getInfrastructures().stream().anyMatch(infrastructure -> infrastructure.getApplications() != null));
    assertTrue(customer1.getInfrastructures().stream().anyMatch(infrastructure -> infrastructure.getComponents() != null));
    assertEquals(customer1.getBusinessCapabilities().size(), 1);
    assertTrue(customer1.getBusinessCapabilities().stream().anyMatch(capability -> capability.getSubCapabilities() != null));
    assertEquals(customer1.getApplications().size(), 1);
    assertTrue(customer1.getApplications().stream().anyMatch(application -> application.getSubCapabilities() != null));
    assertTrue(customer1.getApplications().stream().anyMatch(application -> application.getInfrastructures() != null));
    assertTrue(customer1.getApplications().stream().anyMatch(application -> application.getComponents() != null));
    assertEquals(customer1.getComponents().size(), 1);
    assertTrue(customer1.getComponents().stream().anyMatch(component -> component.getApplications() != null));
    assertTrue(customer1.getComponents().stream().anyMatch(component -> component.getInfrastructures() != null));
    assertEquals(customer1.getProjects().size(), 1);
    customerService.deleteCustomer(customer1.getId());
    Optional<Customer> customer2 = customerRepository.findById(customer1.getId());
    assertEquals(customer2.isEmpty(), true);
  }

  public Customer getEntireCustomerPayload() {

    AuditInfo auditInfo = new AuditInfo();
    auditInfo.setCreatedBy("test@admin.com");

    customer1.setCustomerName("Cust1");
    customer1.setAuditInfo(auditInfo);
    customer1 = customerRepository.save(customer1);

    Infrastructure infrastructure = new Infrastructure();
    infrastructure.setAuditInfo(auditInfo);
    infrastructure.setCustomer(customer1);
    infrastructure.setName("In1");
    infrastructure = infrastructureRepository.save(infrastructure);

    Application application = new Application();
    application.setAuditInfo(auditInfo);
    application.setCustomer(customer1);
    application.setName("App1");
    application = applicationRepository.save(application);

    Component component = new Component();
    component.setAuditInfo(auditInfo);
    component.setCustomer(customer1);
    component.setComponentName("Comp1");
    component = componentRepository.save(component);

    BusinessCapability businessCapability = new BusinessCapability();
    businessCapability.setCustomer(customer1);
    businessCapability.setName("Bus1");
    businessCapability = businessCapabilityRepository.save(businessCapability);

    SubCapability subCapability = new SubCapability();
    subCapability.setBusinessCapability(businessCapability);
    subCapability.setName("Sub1");
    subCapability = subCapabilityRepository.save(subCapability);
    businessCapability.setSubCapabilities(new HashSet<>(Arrays.asList(subCapability)));

    Project project =  new Project();
    project.setCustomer(customer1);
    project.setAtlasProjectName("Proj1");
    project.setType(ProjectType.MIGRATION);

    Migration migration = new Migration(project);
    migration = migrationRepository.save(migration);

    MigrationWave wave = new MigrationWave();
    wave.setName("Wave1");
    wave.setMigration(migration);
    wave = migrationWaveRepository.save(wave);

    MigrationRecord record = new MigrationRecord();
    record.setMigrationWave(wave);
    record.setPortfolioEntityType(EntityType.APPLICATION);
    record.setStatus(MigrationStatus.COMPLETE);
    record.setPortfolioEntityId(application.getId());
    record = migrationRecordRepository.save(record);

    wave.setMigrationRecords(new HashSet<>(Arrays.asList(record)));
    migration.setWaves(Arrays.asList(wave));

    SubCapabilityApp subCapabilityApp = new SubCapabilityApp();
    subCapabilityApp.setComments("test");
    subCapabilityApp.setSubCapability(subCapability);
    subCapabilityApp.setApplication(application);
    subCapabilityApp.setSubCapabilityAppId(new SubCapabilityAppId(application.getId(), subCapability.getId()));
    subCapabilityApp = subCapabilityAppRepository.save(subCapabilityApp);

    application.setSubCapabilities(new HashSet<>(Arrays.asList(subCapabilityApp)));
    subCapability.setApplications(new HashSet<>(Arrays.asList(subCapabilityApp)));

    AppComp appComp = new AppComp();
    appComp.setApplication(application);
    appComp.setComponent(component);
    appComp.setDescription("App Comp 1");
    appComp.setId(new AppCompId(application.getId(),component.getId()));
    appComp = appCompRepository.save(appComp);

    AppInfra appInfra = new AppInfra();
    appInfra.setApplication(application);
    appInfra.setInfrastructure(infrastructure);
    appInfra.setDescription("App Infra 1");
    appInfra.setId(new AppInfraId(application.getId(), infrastructure.getId()));
    appInfra = appInfraRepository.save(appInfra);

    InfraComp infraComp = new InfraComp();
    infraComp.setComponent(component);
    infraComp.setInfrastructure(infrastructure);
    infraComp.setDescription("Infra Comp 2");
    infraComp.setId(new InfraCompId(component.getId(), infrastructure.getId()));
    infraComp = infraCompRepository.save(infraComp);

    application.setInfrastructures(new HashSet<>(Arrays.asList(appInfra)));
    application.setComponents(new HashSet<>(Arrays.asList(appComp)));
    infrastructure.setApplications(new HashSet<>(Arrays.asList(appInfra)));
    infrastructure.setComponents(new HashSet<>(Arrays.asList(infraComp)));
    component.setApplications(new HashSet<>(Arrays.asList(appComp)));
    component.setInfrastructures(new HashSet<>(Arrays.asList(infraComp)));

    application = applicationRepository.save(application);
    infrastructure = infrastructureRepository.save(infrastructure);
    component = componentRepository.save(component);
    subCapability = subCapabilityRepository.save(subCapability);
    businessCapability = businessCapabilityRepository.save(businessCapability);

    customer1.setInfrastructures(new HashSet<>(Arrays.asList(infrastructure)));
    customer1.setBusinessCapabilities(new HashSet<>(Arrays.asList(businessCapability)));
    customer1.setComponents(new HashSet<>(Arrays.asList(component)));
    customer1.setApplications(new HashSet<>(Arrays.asList(application)));
    customer1.setProjects(new HashSet<>(Arrays.asList(project)));
    customer1 = customerRepository.save(customer1);

    return customer1;
  }
}
