package com.version1.pat.customer.portfolio.component;

import com.version1.pat.customer.portfolio.application.Application;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.changelog.Change;
import com.version1.pat.customer.changelog.ChangeLogService;
import com.version1.pat.util.AuthUtilsTest;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.CustomerTest;
import com.version1.pat.customer.config.CustomerConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

@ExtendWith(MockitoExtension.class)
class ComponentServiceTest {

    @Mock
    private CustomerService customerService;
    @Mock
    private CustomerConfigService CustomerConfigService;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private ComponentRepository componentRepository;
    @Mock
    private ChangeLogService changeLogService;
    @InjectMocks
    private ComponentService componentService;

    private List<Component> mockComponents = new ArrayList<>();
    private Component mockComp = new Component();
    private Customer mockCustomer;
    private Component uniqueOnId = new Component();
    private Component uniqueOnName = new Component();
    private Component duplicateOnName1 = new Component();
    private Component duplicateOnName2 = new Component();

    @BeforeEach
    public void setUp() {
        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        mockComp.setId(1L);
        mockComp.setComponentName("Comp Example");
        mockComp.setAuditInfo(auditInfo);
        mockComp.setInScope(true);
        mockComponents.add(mockComp);
        mockCustomer = CustomerTest.getMockCustomer();
        mockCustomer.getComponents().add(mockComp);

        uniqueOnId.setId(1l);
        uniqueOnId.setAuditInfo(auditInfo);

        uniqueOnName.setId(2l);
        uniqueOnName.setAuditInfo(auditInfo);
        uniqueOnName.setComponentName("VM1");

        duplicateOnName1.setId(3l);
        duplicateOnName1.setAuditInfo(auditInfo);
        duplicateOnName1.setComponentName("VM2");

        duplicateOnName2.setId(4l);
        duplicateOnName2.setAuditInfo(auditInfo);
        duplicateOnName2.setComponentName("VM2");

        mockCustomer.getComponents().addAll(Arrays.asList(uniqueOnId, uniqueOnName, duplicateOnName1, duplicateOnName2));
    }

    @Test
    public void testGetComponentsForCustomer() {
        Long customerId = 1L;
        Long expected = 1L;

        when(componentRepository.getComponentsForCustomer(customerId)).thenReturn(mockComponents);

        List<Component> actual = componentService.getComponentsForCustomer(1L);

        verify(componentRepository, times(1)).getComponentsForCustomer(eq(customerId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Comp Example", actual.get(0).getComponentName());
    }

    @Test
    public void testGetComponentsForInfrastructure() {
        Long customerId = 1L;
        Long infrastructureId = 1L;
        Long expected = 1L;

        when(componentRepository.getComponentsForInfrastructure(customerId, infrastructureId)).thenReturn(mockComponents);

        List<Component> actual = componentService.getComponentsForInfrastructure(customerId, infrastructureId);

        verify(componentRepository, times(1)).getComponentsForInfrastructure(customerId, infrastructureId);

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Comp Example", actual.get(0).getComponentName());

    }

    @Test
    public void testGetComponentsForApplication() {
        Long customerId = 1L;
        Long applicationId = 1L;
        Long expected = 1L;

        when(componentRepository.getComponentsForApplication(customerId, applicationId)).thenReturn(mockComponents);

        List<Component> actual = componentService.getComponentsForApplication(customerId, applicationId);

        verify(componentRepository, times(1)).getComponentsForApplication(eq(customerId), eq(applicationId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Comp Example", actual.get(0).getComponentName());
    }

    @Test
    public void testGetUnlinkedComponentsForInfrastructure() {
        Long customerId = 1L;
        Long infrastructureId = 1L;
        Long expected = 1L;

        when(componentRepository.getUnlinkedComponentsForInfrastructure(customerId, infrastructureId)).thenReturn(mockComponents);

        List<Component> actual = componentService.getUnlinkedComponentsForInfrastructure(customerId, infrastructureId);

        verify(componentRepository, times(1)).getUnlinkedComponentsForInfrastructure(eq(customerId), eq(infrastructureId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Comp Example", actual.get(0).getComponentName());
    }

    @Test
    public void testGetUnlinkedComponentsForApplication() {
        Long customerId = 1L;
        Long applicationId = 1L;
        Long expected = 1L;

        when(componentRepository.getUnlinkedComponentsForApplication(customerId, applicationId)).thenReturn(mockComponents);

        List<Component> actual = componentService.getUnlinkedComponentsForApplication(customerId, applicationId);

        verify(componentRepository, times(1)).getUnlinkedComponentsForApplication(eq(customerId), eq(applicationId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Comp Example", actual.get(0).getComponentName());
    }

    @Test
    public void testSaveComponent() {
        ComponentDto componentDto = new ComponentDto();
        componentDto.setId(1L);
        componentDto.setCustomerId(1L);
        componentDto.setComponentName("Test componentDto");
        AuthUtilsTest.setupMock();

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));

        assertEquals(mockComp.getDataCompletenessDerived(), null);

        componentService.saveSingle(componentDto);

        verify(componentRepository, times(1)).save(mockComp);

        assertEquals(mockComp.getDataCompletenessDerived(), 12);
    }

    @Test
    public void test_saveListOfDtos_MatchOnId() {
        List<ComponentDto> records = new ArrayList<>();
        ComponentDto dto1 = new ComponentDto();
        dto1.setId(uniqueOnId.getId());
        dto1.setCustomerId(1L);
        dto1.setComponentName("Updated name");
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));
        AuthUtilsTest.setupMock();

        componentService.saveList(records);

        verify(componentRepository, times(1)).save(eq(uniqueOnId));
    }

    @Test
    public void test_saveListOfDtos_MatchOnName() {
        List<ComponentDto> records = new ArrayList<>();
        ComponentDto dto1 = new ComponentDto();
        dto1.setCustomerId(1L);
        dto1.setComponentName(uniqueOnName.getComponentName());
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));
        AuthUtilsTest.setupMock();

        componentService.saveList(records);

        verify(componentRepository, times(1)).save(eq(uniqueOnName));
    }

    @Test
    public void test_saveListOfDtos_DuplicateOnName() {
        List<ComponentDto> records = new ArrayList<>();
        ComponentDto dto1 = new ComponentDto();
        dto1.setCustomerId(1L);
        dto1.setComponentName(duplicateOnName1.getComponentName());
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        componentService.saveList(records);

        ArgumentCaptor<Component> argument = ArgumentCaptor.forClass(Component.class);
        verify(componentRepository, times(1)).save(argument.capture());
        assertNull(argument.getValue().getId());
    }

    @Test
    public void test_saveListOfDtos_NewRecord() {
        List<ComponentDto> records = new ArrayList<>();
        ComponentDto dto1 = new ComponentDto();
        dto1.setCustomerId(1L);
        dto1.setComponentName("Brand new record");
        records.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        componentService.saveList(records);

        ArgumentCaptor<Component> argument = ArgumentCaptor.forClass(Component.class);
        verify(componentRepository, times(1)).save(argument.capture());
        assertNull(argument.getValue().getId());
    }

    @Test
    public void testGetComponentById() {
        Long customerId = 1L;
        Long componentId = 1L;
        Long expected = 1L;

        when(componentRepository.findById(componentId)).thenReturn(Optional.ofNullable(mockComp));

        Component actual = componentService.getComponentById(customerId, componentId);

        verify(componentRepository, times(1)).findById(eq(customerId));

        assertEquals(expected, actual.getId());
        assertEquals("Comp Example", actual.getComponentName());
    }

    @Test
    public void testDeleteComponent() {
        Long customerId = 1L;
        Long componentId = 1L;

        when(componentRepository.findById(componentId)).thenReturn(Optional.ofNullable(uniqueOnId));

        componentService.deleteComponent(customerId, uniqueOnId.getId());

        verify(componentRepository, times(1)).findById(eq(uniqueOnId.getId()));
        verify(componentRepository, times(1)).deleteById(eq(uniqueOnId.getId()));
    }

    @Test
    public void testGetComponentsForMigration() {
        Long customerId = 1L;

        when(componentRepository.getUnlinkedComponentsForMigration(customerId))
            .thenReturn(mockComponents);

        List<Component> actual = componentService.getUnlinkedComponentsForMigration(customerId);

        verify(componentRepository, times(1))
            .getUnlinkedComponentsForMigration(eq(customerId));

        assertEquals(1L, actual.get(0).getId());
        assertEquals("Comp Example", actual.get(0).getComponentName());
    }
}