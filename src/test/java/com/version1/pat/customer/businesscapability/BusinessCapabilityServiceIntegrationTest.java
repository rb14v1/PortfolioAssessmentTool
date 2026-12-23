package com.version1.pat.customer.businesscapability;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.Project;
import com.version1.pat.customer.ProjectType;
import com.version1.pat.customer.migration.Migration;
import com.version1.pat.customer.migration.MigrationRepository;
import com.version1.pat.customer.migration.wave.MigrationWave;
import com.version1.pat.customer.migration.wave.MigrationWaveRepository;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecord;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecordRepository;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.rules.RulesService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import javax.transaction.Transactional;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class BusinessCapabilityServiceIntegrationTest {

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

    @Autowired
    private MigrationRepository migrationRepository;

    @Autowired
    private MigrationWaveRepository migrationWaveRepository;

    @Autowired
    private MigrationRecordRepository migrationRecordRepository;

    @Autowired
    private RulesService rulesService;

    private BusinessCapability businessCapability = new BusinessCapability();

    private SubCapability subCapability = new SubCapability();

    private Customer customer = new Customer();

    private Application application = new Application();

    private SubCapabilityApp subCapabilityApp = new SubCapabilityApp();

    private CapabilityDto capabilityDto = new CapabilityDto();

    private Application application1 = new Application();

    private SubCapabilityApp subCapabilityApp1 = new SubCapabilityApp();

    private BusinessCapability businessCapability1 = new BusinessCapability();

    private SubCapability subCapability1 = new SubCapability();

    @BeforeAll
    @Commit
    public void beforeSetup() {

        customer.setCustomerName("Project 3");
        customer = customerRepository.save(customer);

        capabilityDto.setId(10L);
        capabilityDto.setName("Test capability");
        capabilityDto.setDescription("Description");

        businessCapability.setId(1L);
        businessCapability.setName("Business Capability");
        businessCapability.setCustomer(customer);
        businessCapability = businessCapabilityRepository.save(businessCapability);

        businessCapability1.setName("Business Capability");
        businessCapability1.setCustomer(customer);
        businessCapability1 = businessCapabilityRepository.save(businessCapability1);

        subCapability.setId(1L);
        subCapability.setName("Sub1");
        subCapability.setDescription("Description");
        subCapability.setBusinessCapability(businessCapability);
        subCapability = subCapabilityRepository.save(subCapability);

        subCapability1.setName("Sub Capability");
        subCapability1.setDescription("Description");
        subCapability1.setBusinessCapability(businessCapability1);
        subCapability1 = subCapabilityRepository.save(subCapability1);

        application.setName("App1");
        application.setHealthRAGDerived("Green");
        application = applicationRepository.save(application);

        application1.setName("App2");
        application1.setHealthRAGDerived("Green");
        application1 = applicationRepository.save(application1);

        subCapabilityApp.setApplication(application);
        subCapabilityApp.setSubCapability(subCapability);
        subCapabilityApp.setSubCapabilityAppId(new SubCapabilityAppId(application.getId(),subCapability.getId()));
        subCapabilityAppRepository.save(subCapabilityApp);

        subCapabilityApp1.setApplication(application1);
        subCapabilityApp1.setSubCapability(subCapability1);
        subCapabilityApp1.setSubCapabilityAppId(new SubCapabilityAppId(application1.getId(),subCapability1.getId()));
        subCapabilityAppRepository.save(subCapabilityApp1);

        application.setSubCapabilities(new HashSet<>(Arrays.asList(subCapabilityApp)));
        subCapability.setApplications(new HashSet<>(Arrays.asList(subCapabilityApp)));

        application1.setSubCapabilities(new HashSet<>(Arrays.asList(subCapabilityApp1)));
        subCapability1.setApplications(new HashSet<>(Arrays.asList(subCapabilityApp1)));

        Project project = new Project();
        project.setId(1l);
        project.setAtlasProjectCode(89471285);
        project.setAtlasProjectName("AWS Migration Project");
        project.setType(ProjectType.MIGRATION);
        project.setCustomer(customer);

        customer.setProjects(new HashSet<>(Arrays.asList(project)));

        Migration migration = new Migration(project);
        migration.setId(1l);
        project.setMigration(migration);
        migrationRepository.save(migration);

        MigrationWave migrationWave = new MigrationWave();
        migrationWave.setMigration(migration);
        migrationWave.setId(1l);
        migrationWave.setName("test");
        migrationWave.setStatus(MigrationStatus.NOT_STARTED);
        migrationWaveRepository.save(migrationWave);

        MigrationRecord migrationRecord = new MigrationRecord();
        migrationRecord.setMigrationWave(migrationWave);
        migrationRecord.setId(1L);
        migrationRecord.setPortfolioEntityId(application.getId());
        migrationRecord.setPortfolioEntityType(EntityType.APPLICATION);
        migrationRecord.setStatus(MigrationStatus.NOT_STARTED);
        migrationRecordRepository.save(migrationRecord);

        migration.setWaves(Arrays.asList(migrationWave));
        migrationWave.setMigrationRecords(new HashSet<>(Arrays.asList(migrationRecord)));

        customer.setBusinessCapabilities(new HashSet<>(Arrays.asList(businessCapability,businessCapability1)));
        businessCapability.setSubCapabilities(new HashSet<>(Arrays.asList(subCapability)));
        businessCapability1.setSubCapabilities(new HashSet<>(Arrays.asList(subCapability1)));

    }

    @Test
    public void saveBusinessCapabilityTest(){
        CapabilityDto sub = new CapabilityDto();
        sub.setName("SaveSubCapabilityTest");
        sub.setDescription("Description");
        businessCapabilityService.saveSubCapabilities(customer.getId(), businessCapability.getId(), Arrays.asList(sub));
        Optional<SubCapability> optionalSubCapability = subCapabilityRepository.findAll().stream()
                .filter(s -> s.getName().equals(sub.getName())).findFirst();
        assertEquals(optionalSubCapability.isEmpty(), false);
    }

    @Test
    public void saveSubCapabilityTest(){
        CapabilityDto sub = new CapabilityDto();
        sub.setName("SaveSubCapabilityTest");
        sub.setDescription("Description");

        businessCapabilityService.saveSubCapabilities(customer.getId(), businessCapability.getId(), Arrays.asList(sub));
        Optional<SubCapability> optionalSubCapability = subCapabilityRepository.findAll().stream()
                .filter(s -> s.getName().equals(sub.getName())).findFirst();
        assertEquals(optionalSubCapability.isEmpty(), false);
    }

    @Test
    public void getBusinessCapabilityForCustomerTest(){
        List<BusinessCapability> businessCapabilities = businessCapabilityService.getbusinesscapabilitiesforcustomer(customer.getId());
        assertEquals(businessCapabilities.isEmpty(), false);
    }

    @Test
    public void getBusinessCapabilityByIdTest(){
        BusinessCapability businessCapability1 = businessCapabilityService.getBusinessCapabilityById(customer.getId(), businessCapability.getId());
        assertEquals(businessCapability1.getId(), businessCapability.getId());
    }

    @Test
    public void getSubCapabilitiesForBusinessTest(){
        List<SubCapability> subCapabilities = businessCapabilityService.getSubCapabilitiesForBusiness(businessCapability.getId());
        assertEquals(subCapabilities.isEmpty(), false);
    }

    @Test
    public void getSubCapabilitiesForApplicationTest(){
        List<SubCapability> subCapabilities = businessCapabilityService.getSubCapabilitiesForApplication(businessCapability.getId(), application.getId());
        assertEquals(subCapabilities.isEmpty(), false);
    }

//    @Test
//    public void getUnlinkedSubCapabilitiesForApplicationTest(){
//        List<SubCapability> subCapabilities = businessCapabilityService.getUnlinkedSubCapabilitiesForApplication(businessCapability.getId(), application.getId());
//        assertEquals(subCapabilities.isEmpty(), true);
//    }

    @Test
    public void getSubCapabilityByIdTest(){
        SubCapability subCapabilityRecord = businessCapabilityService.getSubCapabilityById(businessCapability.getId(), subCapability.getId());
        assertEquals(subCapabilityRecord.getName(), subCapability.getName());
    }

    @Test
    void linkSubCapabilitiesToApplicationsTest() {
        SubCapabilitiesToAppLinkingDto subCapabilitiesToAppLinkingDto = new SubCapabilitiesToAppLinkingDto();
        subCapabilitiesToAppLinkingDto.setSubCapabilityId(subCapability.getId());
        subCapabilitiesToAppLinkingDto.setApplicationId(application.getId());
        businessCapabilityService.linkSubCapabilitiesToApplications(customer.getId(), businessCapability.getId(), Arrays.asList(subCapabilitiesToAppLinkingDto));
        SubCapability subCapabilityRecord = businessCapabilityService.getSubCapabilityById(businessCapability.getId(), subCapability.getId());
        assertEquals(subCapabilityRecord.getHealthRAG(), application.getHealthRAGDerived());
        assertEquals(subCapabilityRecord.getMigrationStatus(), MigrationStatus.NOT_STARTED);
    }

    @Test
    void deleteBusinessCapabilitiesTest() {
        businessCapabilityService.deleteBusinessCapabilities(customer.getId(), Arrays.asList(businessCapability.getId()));
        Optional<BusinessCapability> businessCapability1 = businessCapabilityRepository.findById(businessCapability.getId());
        assertEquals(businessCapability1.isEmpty(), true);
    }

    @Test
    void deleteSubCapabilitiesTest() {
        businessCapabilityService.deleteSubCapabilities(customer.getId(), businessCapability1.getId(), Arrays.asList(subCapability1.getId()));
        Optional<SubCapability> capability = subCapabilityRepository.findById(subCapability1.getId());
        assertEquals(capability.isEmpty(), true);
    }

    @Test
    void getCapabilitiesSummaryForCustomerTest() {
        CapabilitiesSummaryDto dto = businessCapabilityService.getCapabilitiesSummaryForCustomer(customer.getId());
        assertEquals(dto.getTotalBusinessCapabilities(), String.valueOf(customer.getBusinessCapabilities().size()));
        assertEquals(dto.getTotalBusinessCapabilities(), String.valueOf(customer.getBusinessCapabilities().stream().map(BusinessCapability::getSubCapabilities).flatMap(Collection::stream).collect(Collectors.toList()).size()));
    }

}
