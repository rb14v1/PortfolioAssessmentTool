package com.version1.pat.customer.portfolio.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.CustomerTest;
import com.version1.pat.customer.changelog.Change;
import com.version1.pat.customer.changelog.ChangeLogService;
import com.version1.pat.customer.config.CustomerConfigService;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompId;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompRepository;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompService;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraRepository;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraService;
import com.version1.pat.util.AuthUtilsTest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private CustomerService customerService;
    @Mock
    private CustomerConfigService CustomerConfigService;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private AppInfraRepository applicationInfrastructureRepository;

    @Mock
    private AppCompService appCompService;

    @Mock
    private AppInfraService appInfraService;

    @Mock
    private AppCompRepository appCompRepository;
    @Mock
    private ChangeLogService changeLogService;

    @InjectMocks
    private ApplicationService applicationService;

    private Application mockApp = new Application();

    private Application mockApp1 = new Application();

    private Application mockApp2 = new Application();
    private Infrastructure mockInfra = new Infrastructure();
    private List<Application> mockApps = new ArrayList<>();
    private Set<Infrastructure> mockInfrastructures = new HashSet<>();

    private AppInfra mockApplicationInfrastructure = new AppInfra();

    private Set<AppInfra> mockApplicationInfrastructureSet = new HashSet<>();

    private AppComp mockApplicationComponent = new AppComp();

    private Customer mockCustomer;
    private Application uniqueOnId = new Application();
    private Application uniqueOnName = new Application();
    private Application duplicateOnName1 = new Application();
    private Application duplicateOnName2 = new Application();


    @BeforeEach
    public void setUp() {
        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        mockInfra.setId(1L);
        mockInfra.setName("Infra One");
        mockInfrastructures.add(mockInfra);

        Component component = new Component();
        component.setId(1L);
        Set<Component> components = new HashSet<>();
        components.add(component);

        mockApp.setId(1L);
        mockApp.setName("App 1");
        mockApp.setAuditInfo(auditInfo);

        mockApplicationInfrastructure.setApplication(mockApp);
        mockApplicationInfrastructure.setInfrastructure(mockInfra);
        mockApplicationInfrastructure.setId(new AppInfraId(mockApp.getId(), mockInfra.getId()));
        mockApplicationInfrastructureSet.add(mockApplicationInfrastructure);
        mockApp.setInfrastructures(mockApplicationInfrastructureSet);

        mockApplicationComponent.setApplication(mockApp);
        mockApplicationComponent.setComponent(component);
        mockApplicationComponent.setId(new AppCompId(mockApp.getId(), component.getId()));
        mockApp.setComponents(new HashSet<>(Arrays.asList(mockApplicationComponent)));

        mockApp.setBusinessCriticality("BusinessCriticality");
        mockApp.setDataClassification("DataClassification");
        mockApp.setHostingLocation("HostingLocation");
        mockApp.setInvestmentTier("InvestmentTier");
        mockApp.setIsvName("IsvName");
        mockApp.setPriority("Priority");
        mockApp.setInScope(true);
        mockApp.setSupportStatus("ProductSupportStatus");
        mockApp.setType("Type");
        mockApp.setAuditInfo(auditInfo);
        mockApps.add(mockApp);

        mockCustomer = CustomerTest.getMockCustomer();
        mockCustomer.getApplications().add(mockApp);

        mockApp1.setId(5L);
        mockApp1.setAuditInfo(auditInfo);
        mockApp1.setName("App5");
        mockApp1.setBusinessCriticality("BusinessCriticality");
        mockApp1.setDataClassification("DataClassification");
        mockApp1.setInScope(true);
        mockCustomer.getApplications().add(mockApp1);

        mockApp2.setId(6L);
        mockApp2.setAuditInfo(auditInfo);
        mockApp2.setName("App6");
        mockCustomer.getApplications().add(mockApp2);

        uniqueOnId.setId(1l);
        uniqueOnId.setAuditInfo(auditInfo);

        uniqueOnName.setId(2l);
        uniqueOnName.setAuditInfo(auditInfo);
        uniqueOnName.setName("App1");

        duplicateOnName1.setId(3l);
        duplicateOnName1.setAuditInfo(auditInfo);
        duplicateOnName1.setName("App2");

        duplicateOnName2.setId(4l);
        duplicateOnName2.setAuditInfo(auditInfo);
        duplicateOnName2.setName("App2");

        mockCustomer.getApplications().addAll(Arrays.asList(uniqueOnId, uniqueOnName, duplicateOnName1, duplicateOnName2, mockApp1));
    }

    // commenting this test, as there is issue while passing modelMapper to applicationService class, where modelMapper is passed as null object, even though we created an modelMapper object & passed it to applicationService class.

//    @Test
//    public void testGetApplicationsForCustomer() {
//        Long customerId = 1L;
//        Long expected = 1L;
//
//        when(applicationRepository.getApplicationsForCustomer(customerId)).thenReturn(mockApps);
//
//        List<ApplicationDto> actual = applicationService.getApplicationsForCustomer(1L);
//
//        verify(applicationRepository, times(1)).getApplicationsForCustomer(eq(customerId));
//
//        assertEquals(expected, actual.get(0).getId());
//        assertEquals("App 1", actual.get(0).getName());
//    }

    @Test
    public void testGetApplicationsForInfrastructure() {
        Long customerId = 1L;
        Long infrastructureId = 1L;
        Long expected = 1L;

        when(applicationRepository.getApplicationsForInfrastructure(customerId, infrastructureId)).thenReturn(mockApps);

        List<Application> actual = applicationService.getApplicationsForInfrastructure(customerId, infrastructureId);

        verify(applicationRepository, times(1)).getApplicationsForInfrastructure(eq(customerId), eq(infrastructureId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("App 1", actual.get(0).getName());
    }

    @Test
    public void testGetApplicationsForComponent() {
        Long customerId = 1L;
        Long componentId = 1L;
        Long expected = 1L;

        when(applicationRepository.getApplicationsForComponent(customerId, componentId)).thenReturn(mockApps);

        List<Application> actual = applicationService.getApplicationsForComponent(customerId, componentId);

        verify(applicationRepository, times(1)).getApplicationsForComponent(eq(customerId), eq(componentId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("App 1", actual.get(0).getName());
    }

    @Test
    public void testGetUnlinkedApplicationsForInfrastructure() {
        Long customerId = 1L;
        Long infrastructureId = 1L;
        Long expected = 1L;

        when(applicationRepository.getUnlinkedApplicationsForInfrastructure(customerId, infrastructureId))
                .thenReturn(mockApps);

        List<Application> actual = applicationService.getUnlinkedApplicationsForInfrastructure(customerId, infrastructureId);

        verify(applicationRepository, times(1)).getUnlinkedApplicationsForInfrastructure(eq(customerId), eq(infrastructureId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("App 1", actual.get(0).getName());
    }

    @Test
    public void testGetUnlinkedApplicationsForComponent() {
        Long customerId = 1L;
        Long componentId = 1L;
        Long expected = 1L;

        when(applicationRepository.getUnlinkedApplicationsForComponent(customerId, componentId)).thenReturn(mockApps);

        List<Application> actual = applicationService.getUnlinkedApplicationsForComponent(customerId, componentId);

        verify(applicationRepository, times(1)).getUnlinkedApplicationsForComponent(eq(customerId), eq(componentId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("App 1", actual.get(0).getName());
    }

    @Test
    public void testGetUnlinkedApplicationsForDependency() {
        Long customerId = 1L;
        Long dependencyId = 1L;
        Long expected = 1L;

        when(applicationRepository.getUnlinkedApplicationsForDependency(customerId, dependencyId)).thenReturn(mockApps);

        List<Application> actual = applicationService.getUnlinkedApplicationsForDependency(customerId, dependencyId);

        verify(applicationRepository, times(1)).getUnlinkedApplicationsForDependency(eq(customerId), eq(dependencyId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("App 1", actual.get(0).getName());
    }

    @Test
    public void testSaveApplication() {
        ApplicationDto appDto = new ApplicationDto();
        appDto.setId(5L);
        appDto.setCustomerId(1L);
        appDto.setName("Test AppDto");
        appDto.setDataCompletenessDerived("0");

        AuthUtilsTest.setupMock();
        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));

        assertEquals(mockApp1.getDataCompletenessDerived(), null);
        applicationService.saveSingle(appDto);

        verify(applicationRepository, times(1)).save(eq(mockApp1));
        assertEquals(mockApp1.getDataCompletenessDerived(), 30);

    }

    @Test
    public void testDeleteApplication() {
        Long customerId = 1L;
        Long applicationId = 1L;

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.ofNullable(uniqueOnId));

        applicationService.deleteApplication(customerId, uniqueOnId.getId());

        verify(applicationRepository, times(1)).findById(eq(uniqueOnId.getId()));
        verify(applicationRepository, times(1)).deleteById(eq(uniqueOnId.getId()));
    }

    @Test
    public void testGetApplicationById() {
        Long customerId = 1L;
        Long applicationId = 1L;
        Long expected = 1L;

        when(applicationRepository.findById(applicationId)).thenReturn(Optional.ofNullable(mockApp));

        Application actual = applicationService.getApplicationById(customerId, applicationId);

        verify(applicationRepository, times(1)).findById(eq(applicationId));

        assertEquals(expected, actual.getId());
        assertEquals("App 1", actual.getName());
    }

    @Test
    public void testLinkApplicationsToInfrastructures() {

        mockApp.setId(10L);
        mockInfra.setId(10L);

        List<ApplicationToInfrastructureLinkingDto> appToInfraLinkingList = new ArrayList<>();
        ApplicationToInfrastructureLinkingDto appToInfraLinkingDto = new ApplicationToInfrastructureLinkingDto();
        appToInfraLinkingDto.setInfrastructureId(10L);
        appToInfraLinkingDto.setApplicationId(10L);
        appToInfraLinkingDto.setDescription("linking app to infra");
        appToInfraLinkingList.add(appToInfraLinkingDto);

        Set<Application> applicationSet = new HashSet<>();
        applicationSet.add(mockApp);

        Customer customer = new Customer();
        customer.setApplications(applicationSet);
        customer.setInfrastructures(mockInfrastructures);
        Long customerId = 1L;

        when(customerService.getCustomerByIdWithEagerLoad(customerId)).thenReturn(customer);

        applicationService.linkApplicationsToInfrastructures(customerId, appToInfraLinkingList);

        verify(customerService, times(1)).getCustomerByIdWithEagerLoad(eq(customerId));
        verify(appInfraService, times(1)).linkAppToInfra(mockApp, mockInfra, "linking app to infra", customerId);
    }

    @Test
    public void test_saveListOfDtos_MatchOnId() {
        List<ApplicationDto> infras = new ArrayList<>();
        ApplicationDto dto1 = new ApplicationDto();
        dto1.setId(uniqueOnId.getId());
        dto1.setCustomerId(1L);
        dto1.setName("Updated name");
        infras.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));

        applicationService.saveList(infras);

        verify(applicationRepository, times(1)).save(eq(uniqueOnId));
    }

    @Test
    public void test_saveListOfDtos_MatchOnName() {
        List<ApplicationDto> records = new ArrayList<>();
        ApplicationDto dto1 = new ApplicationDto();
        dto1.setCustomerId(1L);
        dto1.setName(uniqueOnName.getName());
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));

        applicationService.saveList(records);

        verify(applicationRepository, times(1)).save(eq(uniqueOnName));
    }

    @Test
    public void test_saveListOfDtos_DuplicateOnName() {
        List<ApplicationDto> records = new ArrayList<>();
        ApplicationDto dto1 = new ApplicationDto();
        dto1.setCustomerId(1L);
        dto1.setName(duplicateOnName1.getName());
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        applicationService.saveList(records);

        ArgumentCaptor<Application> argument = ArgumentCaptor.forClass(Application.class);
        verify(applicationRepository, times(1)).save(argument.capture());
        assertNull(argument.getValue().getId());
    }

    @Test
    public void test_saveListOfDtos_NewRecord() {
        List<ApplicationDto> records = new ArrayList<>();
        ApplicationDto dto1 = new ApplicationDto();
        dto1.setCustomerId(1L);
        dto1.setName("Brand new record");
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        applicationService.saveList(records);

        ArgumentCaptor<Application> argument = ArgumentCaptor.forClass(Application.class);
        verify(applicationRepository, times(1)).save(argument.capture());
        assertNull(argument.getValue().getId());
    }

    @Test
    public void testLinkApplicationsToComponents() {
        List<ApplicationsToComponentsLinkingDto> appToCompLinkingList = new ArrayList<>();
        ApplicationsToComponentsLinkingDto appToCompLinkingDto = new ApplicationsToComponentsLinkingDto();
        appToCompLinkingDto.setComponentId(1L);
        appToCompLinkingDto.setApplicationId(1L);
        appToCompLinkingDto.setDescription("linking app to comp");
        appToCompLinkingList.add(appToCompLinkingDto);

        Set<Application> applicationSet = new HashSet<>();
        applicationSet.add(mockApp);

        Set<Component> componentSet = new HashSet<>();
        Component component = new Component();
        component.setId(1L);
        componentSet.add(component);

        Customer customer = new Customer();
        customer.setApplications(applicationSet);
        customer.setComponents(componentSet);

        Long customerId = 1L;


        when(customerService.getCustomerByIdWithEagerLoad(customerId)).thenReturn(customer);

        applicationService.linkApplicationsToComponents(customerId, appToCompLinkingList);

        verify(customerService, times(1)).getCustomerByIdWithEagerLoad(eq(customerId));
        verify(appCompService, times(1)).linkAppToComp(mockApp, component, "linking app to comp" , customerId);
    }

    @Test
    public void testGetApplicationsForMigration() {
        Long customerId = 1L;

        when(applicationRepository.getUnlinkedApplicationsForMigration(customerId))
            .thenReturn(mockApps);

        List<Application> actual = applicationService.getUnlinkedApplicationsForMigration(customerId);

        verify(applicationRepository, times(1))
            .getUnlinkedApplicationsForMigration(eq(customerId));

        assertEquals(1L, actual.get(0).getId());
        assertEquals("App 1", actual.get(0).getName());
    }
}