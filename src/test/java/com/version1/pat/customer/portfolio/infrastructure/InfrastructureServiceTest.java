package com.version1.pat.customer.portfolio.infrastructure;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.CustomerTest;
import com.version1.pat.customer.changelog.Change;
import com.version1.pat.customer.changelog.ChangeLogService;
import com.version1.pat.customer.config.CustomerConfigService;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.datacentre.DataCentreService;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompService;
import com.version1.pat.util.AuthUtilsTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InfrastructureServiceTest {

    @Mock
    private CustomerService customerService;
    @Mock
    private CustomerConfigService CustomerConfigService;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private DataCentreService dataCentreService;

    @Mock
    private InfrastructureRepository infrastructureRepository;
    @Mock
    private ChangeLogService changeLogService;
    @Mock
    private InfraCompService infraCompService;

    @InjectMocks
    private InfrastructureService infrastructureService;

    private List<Infrastructure> mockInfrastructures = new ArrayList<>();
    private Infrastructure uniqueOnId = new Infrastructure();
    private Infrastructure uniqueOnName = new Infrastructure();
    private Infrastructure duplicateOnName1 = new Infrastructure();
    private Infrastructure duplicateOnName2 = new Infrastructure();
    private Infrastructure uniqueOnNameAndHost = new Infrastructure();
    private Infrastructure duplicateOnNameAndHost1 = new Infrastructure();
    private Infrastructure duplicateOnNameAndHost2 = new Infrastructure();
    private Infrastructure uniqueOnNameAndHostAndEnv = new Infrastructure();
    private Infrastructure duplicateOnNameAndHostAndEnv1 = new Infrastructure();
    private Infrastructure duplicateOnNameAndHostAndEnv2 = new Infrastructure();
    private Infrastructure mockInfra = new Infrastructure();

    private Infrastructure mockInfra1 = new Infrastructure();
    private Customer mockCustomer;

    @BeforeEach
    public void setUp() {
        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        mockInfra.setId(1L);
        mockInfra.setName("Infra Name");
        mockInfra.setAuditInfo(auditInfo);
        mockInfra.setVmHost("VmHost");
        mockInfra.setInScope(true);
        mockInfrastructures.add(mockInfra);

        mockInfra1.setId(11L);
        mockInfra1.setName("Infra Name 11");
        mockInfra1.setAuditInfo(auditInfo);
        mockInfra1.setEnvironment("Environment");
        mockInfra1.setInScope(true);
        mockInfrastructures.add(mockInfra1);

        uniqueOnId.setId(1l);
        uniqueOnId.setAuditInfo(auditInfo);

        uniqueOnName.setId(2l);
        uniqueOnName.setAuditInfo(auditInfo);
        uniqueOnName.setName("VM1");

        duplicateOnName1.setId(3l);
        duplicateOnName1.setAuditInfo(auditInfo);
        duplicateOnName1.setName("VM2");

        duplicateOnName2.setId(4l);
        duplicateOnName2.setAuditInfo(auditInfo);
        duplicateOnName2.setName("VM2");

        uniqueOnNameAndHost.setId(5l);
        uniqueOnNameAndHost.setAuditInfo(auditInfo);
        uniqueOnNameAndHost.setName("VM3");
        uniqueOnNameAndHost.setVmHost("VMHOST3");

        duplicateOnNameAndHost1.setId(6l);
        duplicateOnNameAndHost1.setAuditInfo(auditInfo);
        duplicateOnNameAndHost1.setName("VM4");
        duplicateOnNameAndHost1.setVmHost("VMHOST4");

        duplicateOnNameAndHost2.setId(7l);
        duplicateOnNameAndHost2.setAuditInfo(auditInfo);
        duplicateOnNameAndHost2.setName("VM4");
        duplicateOnNameAndHost2.setVmHost("VMHOST4");

        uniqueOnNameAndHostAndEnv.setId(8l);
        uniqueOnNameAndHostAndEnv.setAuditInfo(auditInfo);
        uniqueOnNameAndHostAndEnv.setName("VM5");
        uniqueOnNameAndHostAndEnv.setVmHost("VMHOST5");
        uniqueOnNameAndHostAndEnv.setEnvironment("PROD");

        duplicateOnNameAndHostAndEnv1.setId(9l);
        duplicateOnNameAndHostAndEnv1.setAuditInfo(auditInfo);
        duplicateOnNameAndHostAndEnv1.setName("VM6");
        duplicateOnNameAndHostAndEnv1.setVmHost("VMHOST6");
        duplicateOnNameAndHostAndEnv1.setEnvironment("PROD");

        duplicateOnNameAndHostAndEnv2.setId(10l);
        duplicateOnNameAndHostAndEnv2.setAuditInfo(auditInfo);
        duplicateOnNameAndHostAndEnv2.setName("VM6");
        duplicateOnNameAndHostAndEnv2.setVmHost("VMHOST6");
        duplicateOnNameAndHostAndEnv2.setEnvironment("PROD");

        mockCustomer = CustomerTest.getMockCustomer();
        mockCustomer.getInfrastructures()
            .addAll(Arrays.asList(mockInfra, mockInfra1, uniqueOnId, uniqueOnName, duplicateOnName1, duplicateOnName2, uniqueOnNameAndHost, duplicateOnNameAndHost1,
                duplicateOnNameAndHost2, uniqueOnNameAndHostAndEnv,
                duplicateOnNameAndHostAndEnv1, duplicateOnNameAndHostAndEnv2));
    }

    @Test
    public void testGetInfrastructuresForCustomer() {
        Long customerId = 1L;
        Long expected = 1L;

        when(infrastructureRepository.getInfrastructuresForCustomer(customerId)).thenReturn(mockInfrastructures);

        List<Infrastructure> actual = infrastructureService.getInfrastructuresForCustomer(customerId);

        verify(infrastructureRepository, times(1)).getInfrastructuresForCustomer(eq(customerId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Infra Name", actual.get(0).getName());
    }

    @Test
    public void testGetInfrastructuresForApplication() {
        Long customerId = 1L;
        Long appId = 1L;
        Long expected = 1L;

        when(infrastructureRepository.getInfrastructuresForApplication(customerId, appId)).thenReturn(mockInfrastructures);

        List<Infrastructure> actual = infrastructureService.getInfrastructuresForApplication(customerId, appId);

        verify(infrastructureRepository, times(1)).getInfrastructuresForApplication(eq(customerId), eq(appId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Infra Name", actual.get(0).getName());
    }

    @Test
    public void testGetInfrastructuresForComponent() {
        Long customerId = 1L;
        Long componentId = 1L;
        Long expected = 1L;

        when(infrastructureRepository.getInfrastructuresForComponent(customerId, componentId)).thenReturn(mockInfrastructures);

        List<Infrastructure> actual = infrastructureService.getInfrastructuresForComponent(customerId, componentId);

        verify(infrastructureRepository, times(1))
            .getInfrastructuresForComponent(eq(customerId), eq(componentId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Infra Name", actual.get(0).getName());
    }

    @Test
    public void testGetUnlinkedInfrastructuresForApplication() {
        Long customerId = 1L;
        Long applicationId = 1L;

        when(infrastructureRepository.getUnlinkedInfrastructuresForApplication(customerId, applicationId))
            .thenReturn(mockInfrastructures);

        List<Infrastructure> actual = infrastructureService.getUnlinkedInfrastructuresForApplication(customerId, applicationId);

        verify(infrastructureRepository, times(1))
            .getUnlinkedInfrastructuresForApplication(eq(customerId), eq(applicationId));

        assertEquals(1L, actual.get(0).getId());
        assertEquals("Infra Name", actual.get(0).getName());
    }

    @Test
    public void testGetUnlinkedInfrastructuresForComponent() {
        Long customerId = 1L;
        Long componentId = 1L;

        when(infrastructureRepository.getUnlinkedInfrastructuresForComponent(customerId, componentId))
            .thenReturn(mockInfrastructures);

        List<Infrastructure> actual = infrastructureService.getUnlinkedInfrastructuresForComponent(customerId, componentId);

        verify(infrastructureRepository, times(1))
            .getUnlinkedInfrastructuresForComponent(eq(customerId), eq(componentId));

        assertEquals(1L, actual.get(0).getId());
        assertEquals("Infra Name", actual.get(0).getName());
    }

    @Test
    public void testSaveInfrastructure() {
        InfrastructureDto infrastructureDto = new InfrastructureDto();
        infrastructureDto.setId(11L);
        infrastructureDto.setCustomerId(1L);
        infrastructureDto.setName("Test infrastructureDto");

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));
        AuthUtilsTest.setupMock();

        assertEquals(mockInfra1.getDataCompletenessDerived(), null);

        infrastructureService.saveSingle(infrastructureDto);

        verify(infrastructureRepository, times(1)).save(eq(mockInfra1));

        assertEquals(mockInfra1.getDataCompletenessDerived(), 50);
    }

    @Test
    public void test_saveListOfDtos_MatchOnId() {
        List<InfrastructureDto> records = new ArrayList<>();
        InfrastructureDto dto1 = new InfrastructureDto();
        dto1.setId(uniqueOnId.getId());
        dto1.setCustomerId(1L);
        dto1.setName("VM name");
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));
        AuthUtilsTest.setupMock();

        infrastructureService.saveList(records);

        verify(infrastructureRepository, times(1)).save(eq(uniqueOnId));
    }

    @Test
    public void test_saveListOfDtos_MatchOnName() {
        List<InfrastructureDto> records = new ArrayList<>();
        InfrastructureDto dto1 = new InfrastructureDto();
        dto1.setCustomerId(1L);
        dto1.setName(uniqueOnName.getName());
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));
        AuthUtilsTest.setupMock();

        infrastructureService.saveList(records);

        verify(infrastructureRepository, times(1)).save(eq(uniqueOnName));
    }

    @Test
    public void test_saveListOfDtos_DuplicateOnName() {
        List<InfrastructureDto> records = new ArrayList<>();
        InfrastructureDto dto1 = new InfrastructureDto();
        dto1.setCustomerId(1L);
        dto1.setName(duplicateOnName1.getName());
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        infrastructureService.saveList(records);

        ArgumentCaptor<Infrastructure> argument = ArgumentCaptor.forClass(Infrastructure.class);
        verify(infrastructureRepository, times(1)).save(argument.capture());
        assertNull(argument.getValue().getId());
    }

    @Test
    public void test_saveListOfDtos_MatchOnNameAndHost() {
        List<InfrastructureDto> records = new ArrayList<>();
        InfrastructureDto dto1 = new InfrastructureDto();
        dto1.setCustomerId(1L);
        dto1.setName(uniqueOnNameAndHost.getName());
        dto1.setVmHost(uniqueOnNameAndHost.getVmHost());
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));
        AuthUtilsTest.setupMock();

        infrastructureService.saveList(records);

        verify(infrastructureRepository, times(1)).save(eq(uniqueOnNameAndHost));
    }

    @Test
    public void test_saveListOfDtos_DuplicateOnNameAndHost() {
        List<InfrastructureDto> records = new ArrayList<>();
        InfrastructureDto dto1 = new InfrastructureDto();
        dto1.setCustomerId(1L);
        dto1.setName(duplicateOnNameAndHost1.getName());
        dto1.setVmHost(duplicateOnNameAndHost1.getVmHost());
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        infrastructureService.saveList(records);

        ArgumentCaptor<Infrastructure> argument = ArgumentCaptor.forClass(Infrastructure.class);
        verify(infrastructureRepository, times(1)).save(argument.capture());
        assertNull(argument.getValue().getId());
    }

    @Test
    public void test_saveListOfDtos_MatchOnNameAndHostAndEnv() {
        List<InfrastructureDto> records = new ArrayList<>();
        InfrastructureDto dto1 = new InfrastructureDto();
        dto1.setCustomerId(1L);
        dto1.setName(uniqueOnNameAndHostAndEnv.getName());
        dto1.setVmHost(uniqueOnNameAndHostAndEnv.getVmHost());
        dto1.setEnvironment(uniqueOnNameAndHostAndEnv.getEnvironment());
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));
        AuthUtilsTest.setupMock();

        infrastructureService.saveList(records);

        verify(infrastructureRepository, times(1)).save(eq(uniqueOnNameAndHostAndEnv));
    }

    @Test
    public void test_saveListOfDtos_DuplicateOnNameAndHostAndEnv() {
        List<InfrastructureDto> records = new ArrayList<>();
        InfrastructureDto dto1 = new InfrastructureDto();
        dto1.setCustomerId(1L);
        dto1.setName(duplicateOnNameAndHostAndEnv1.getName());
        dto1.setVmHost(duplicateOnNameAndHostAndEnv1.getVmHost());
        dto1.setEnvironment(duplicateOnNameAndHostAndEnv1.getEnvironment());
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        infrastructureService.saveList(records);

        ArgumentCaptor<Infrastructure> argument = ArgumentCaptor.forClass(Infrastructure.class);
        verify(infrastructureRepository, times(1)).save(argument.capture());
        assertNull(argument.getValue().getId());
    }

    @Test
    public void test_saveListOfDtos_NewRecord() {
        List<InfrastructureDto> records = new ArrayList<>();
        InfrastructureDto dto1 = new InfrastructureDto();
        dto1.setCustomerId(1L);
        dto1.setName("Brand new entry");
        dto1.setVmHost("Brand new entry");
        dto1.setEnvironment("Brand new entry");
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        infrastructureService.saveList(records);

        ArgumentCaptor<Infrastructure> argument = ArgumentCaptor.forClass(Infrastructure.class);
        verify(infrastructureRepository, times(1)).save(argument.capture());
        assertNull(argument.getValue().getId());
    }

    @Test
    public void testGetInfrastructureById() {
        Long customerId = 1L;
        Long infrastructureId = 1L;
        Long expected = 1L;

        when(infrastructureRepository.findById(infrastructureId)).thenReturn(Optional.ofNullable(mockInfra));

        Infrastructure actual = infrastructureService.getInfrastructureById(customerId, infrastructureId);

        verify(infrastructureRepository, times(1)).findById(eq(customerId));

        assertEquals(expected, actual.getId());
        assertEquals("Infra Name", actual.getName());
    }

    @Test
    public void testLinkInfrastructuresToComponents() {
        List<InfrastructuresToComponentsLinkingDto> infrastructuresToComponentsLinkingList = new ArrayList<>();
        InfrastructuresToComponentsLinkingDto infraToCompLinkingDto = new InfrastructuresToComponentsLinkingDto();
        infraToCompLinkingDto.setComponentId(1L);
        infraToCompLinkingDto.setInfrastructureId(1L);
        infraToCompLinkingDto.setDescription("link infra to comp");

        Customer customer = new Customer();
        customer.setCustomerName("Version 1");

        Component component = new Component();
        component.setId(1L);
        component.setComponentName("Test Comp");
        Set<Component> componentSet = new HashSet<>();
        componentSet.add(component);

        customer.setComponents(componentSet);

        Set<Infrastructure> infrastructuresSet = new HashSet<>();
        infrastructuresSet.add(mockInfra);

        customer.setInfrastructures(infrastructuresSet);
        Long customerId = 1L;

        infrastructuresToComponentsLinkingList.add(infraToCompLinkingDto);

        when(customerService.getCustomerByIdWithEagerLoad(customerId)).thenReturn(customer);

        infrastructureService.linkInfrastructuresToComponents(customerId, infrastructuresToComponentsLinkingList);

        verify(customerService, times(1)).getCustomerByIdWithEagerLoad(customerId);
        verify(infraCompService, times(1)).linkInfraToComp(mockInfra, component, "link infra to comp", customerId);

    }

    @Test
    public void testDeleteInfrastructure() {
        Long customerId = 1L;
        Long infrastructureId = 1L;

        when(infrastructureRepository.findById(infrastructureId)).thenReturn(Optional.ofNullable(uniqueOnId));

        infrastructureService.deleteInfrastructure(customerId, uniqueOnId.getId());

        verify(infrastructureRepository, times(1)).findById(eq(uniqueOnId.getId()));
        verify(infrastructureRepository, times(1)).deleteById(eq(uniqueOnId.getId()));
    }

    @Test
    public void testGetUnlinkedInfrastructuresForMigration() {
        Long customerId = 1L;

        when(infrastructureRepository.getUnlinkedInfrastructuresForMigration(customerId))
            .thenReturn(mockInfrastructures);

        List<Infrastructure> actual = infrastructureService.getUnlinkedInfrastructuresForMigration(customerId);

        verify(infrastructureRepository, times(1))
            .getUnlinkedInfrastructuresForMigration(eq(customerId));

        assertEquals(1L, actual.get(0).getId());
        assertEquals("Infra Name", actual.get(0).getName());
    }
}