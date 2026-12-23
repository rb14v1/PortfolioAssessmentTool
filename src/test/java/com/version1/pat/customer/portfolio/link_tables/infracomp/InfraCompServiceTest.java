package com.version1.pat.customer.portfolio.link_tables.infracomp;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InfraCompServiceTest {

    @Mock
    private InfraCompRepository infrastructureComponentRepository;
    @InjectMocks
    private InfraCompService infraCompService;

    private Infrastructure mockinfra = new Infrastructure();

    private Component mockComp = new Component();

    private Customer mockCustomer = new Customer();

    private Set<Infrastructure> infrastructures = new HashSet<>();

    private Set<Component> components = new HashSet<>();

    private InfraComp mockInfrastructureComponent = new InfraComp();

    private List<InfraComp> mockInfrastructureComponentList = new ArrayList<>();


    @BeforeEach
    public void setUp() {

        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Pradeep Maiya");

        mockComp.setId(1L);
        mockComp.setComponentName("Comp 1");
        mockComp.setAuditInfo(auditInfo);
        components.add(mockComp);

        mockinfra.setId(1L);
        mockinfra.setName("Infra 1");
        mockinfra.setAuditInfo(auditInfo);
        infrastructures.add(mockinfra);

    }

    @Test
    public void test_linkInfraToComp() {

        mockCustomer.setId(1L);
        Infrastructure infra = new Infrastructure();
        infra.setId(2L);
        infra.setName("app 2");
        infrastructures.add(infra);

        Component comp = new Component();
        comp.setId(2L);
        comp.setComponentName("comp 2");
        components.add(comp);

        mockCustomer.setInfrastructures(infrastructures);
        mockCustomer.setComponents(components);

        mockInfrastructureComponent.setInfrastructure(mockinfra);
        mockInfrastructureComponent.setComponent(mockComp);

        when(infrastructureComponentRepository.save(mockInfrastructureComponent)).thenReturn(mockInfrastructureComponent);
        when(infrastructureComponentRepository.findByCustomerId(mockCustomer.getId())).thenReturn(mockInfrastructureComponentList);

        infraCompService.linkInfraToComp(mockinfra, mockComp, "test descritpion", mockCustomer.getId());

        verify(infrastructureComponentRepository, times(1)).save(eq(mockInfrastructureComponent));

    }
}
