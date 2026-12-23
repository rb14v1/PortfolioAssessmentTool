package com.version1.pat.customer.portfolio.dependency;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.changelog.Change;
import com.version1.pat.customer.changelog.ChangeLogService;
import com.version1.pat.util.AuthUtilsTest;
import com.version1.pat.customer.Customer;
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
class DependencyServiceTest {

    @Mock
    private CustomerService customerService;
    @Mock
    private CustomerConfigService CustomerConfigService;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private DependencyRepository dependencyRepository;
    @Mock
    private ChangeLogService changeLogService;
    @InjectMocks
    DependencyService dependencyService;

    private List<Dependency> mockDependencies = new ArrayList<>();
    private Dependency mockDependency = new Dependency();
    private Customer mockCustomer;
    private Dependency uniqueOnId = new Dependency();

    @BeforeEach
    public void setUp() {
        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        mockDependency.setId(1L);
        mockDependency.setDependencyType("Dependency Type");
        mockDependency.setExternalRef("TestRef");
        mockDependency.setAuditInfo(auditInfo);
        mockDependency.setInScope(true);
        mockDependencies.add(mockDependency);
        mockCustomer = CustomerTest.getMockCustomer();
        mockCustomer.getDependencies().add(mockDependency);

        uniqueOnId.setId(1l);
        uniqueOnId.setAuditInfo(auditInfo);
    }

    @Test
    public void testGetDependenciesForCustomer() {
        Long customerId = 1L;
        Long expected = 1L;

        when(dependencyRepository.getDependenciesForCustomer(customerId)).thenReturn(mockDependencies);

        List<Dependency> actual = dependencyService.getDependenciesForCustomer(1L);

        verify(dependencyRepository, times(1)).getDependenciesForCustomer(eq(customerId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Dependency Type", actual.get(0).getDependencyType());
    }

    @Test
    public void testGetDependenciesForApplication() {
        Long customerId = 1L;
        Long appId = 1L;
        Long expected = 1L;

        when(dependencyRepository.getDependenciesForApplication(appId, customerId)).thenReturn(mockDependencies);

        List<Dependency> actual = dependencyService.getDependenciesForApplication(appId, customerId);

        verify(dependencyRepository, times(1)).getDependenciesForApplication(eq(appId), eq(customerId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Dependency Type", actual.get(0).getDependencyType());
    }

    @Test
    public void testGetUnlinkedDependenciesForApplication() {
        Long customerId = 1L;
        Long applicationId = 1L;

        when(dependencyRepository.getUnlinkedDependenciesForApplication(customerId, applicationId)).thenReturn(mockDependencies);

        List<Dependency> actual = dependencyService.getUnlinkedDependenciesForApplication(customerId, applicationId);

        verify(dependencyRepository, times(1)).getUnlinkedDependenciesForApplication(eq(customerId), eq(applicationId));

        assertEquals(1L, actual.get(0).getId());
        assertEquals("Dependency Type", actual.get(0).getDependencyType());
    }

    @Test
    public void testSaveDependency() {
        DependencyDto dependencyDto = new DependencyDto();
        dependencyDto.setId(1L);
        dependencyDto.setCustomerId(1L);
        dependencyDto.setDependentOn("Test dependencyDto");

        AuthUtilsTest.setupMock();

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));

        assertEquals(mockDependency.getDataCompletenessDerived(), null);
        dependencyService.saveSingle(dependencyDto);

        verify(dependencyRepository, times(1)).save(eq(mockDependency));
        assertEquals(mockDependency.getDataCompletenessDerived(), 16);
    }

    @Test
    public void test_saveListOfDtos_MatchOnId() {
        List<DependencyDto> infras = new ArrayList<>();
        DependencyDto dto1 = new DependencyDto();
        dto1.setId(1L);
        dto1.setCustomerId(1L);
        dto1.setDependentOn("Dep");
        infras.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        when(changeLogService.getListOfChanges(any(), any())).thenReturn(Arrays.asList(Change.builder().build()));
        AuthUtilsTest.setupMock();

        dependencyService.saveList(infras);

        verify(dependencyRepository, times(1)).save(eq(uniqueOnId));
    }

    @Test
    public void test_saveListOfDtos_NewRecord() {
        List<DependencyDto> infras = new ArrayList<>();
        DependencyDto dto1 = new DependencyDto();
        dto1.setCustomerId(1L);
        dto1.setDependentOn("Dep");
        infras.add(dto1);

        when(customerService.getCustomerByIdWithEagerLoad(1l)).thenReturn(mockCustomer);
        AuthUtilsTest.setupMock();

        dependencyService.saveList(infras);

        ArgumentCaptor<Dependency> argument = ArgumentCaptor.forClass(Dependency.class);
        verify(dependencyRepository, times(1)).save(argument.capture());
        assertNull(argument.getValue().getId());
    }

    @Test
    public void testGetDependencyById() {
        Long customerId = 1L;
        Long dependencyId = 1L;
        Long expected = 1L;

        when(dependencyRepository.findById(dependencyId)).thenReturn(Optional.ofNullable(mockDependency));

        Dependency actual = dependencyService.getDependencyById(customerId, dependencyId);

        verify(dependencyRepository, times(1)).findById(eq(dependencyId));

        assertEquals(expected, actual.getId());
        assertEquals("Dependency Type", actual.getDependencyType());
    }

    @Test
    public void testDeleteDependency() {
        Long customerId = 1L;
        Long dependencyId = 1L;

        when(dependencyRepository.findById(dependencyId)).thenReturn(Optional.ofNullable(uniqueOnId));

        dependencyService.deleteDependency(customerId, uniqueOnId.getId());

        verify(dependencyRepository, times(1)).findById(eq(uniqueOnId.getId()));
        verify(dependencyRepository, times(1)).deleteById(eq(uniqueOnId.getId()));
    }

}