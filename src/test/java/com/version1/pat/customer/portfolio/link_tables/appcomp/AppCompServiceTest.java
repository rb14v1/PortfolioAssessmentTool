package com.version1.pat.customer.portfolio.link_tables.appcomp;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.component.Component;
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
public class AppCompServiceTest {

    @Mock
    private AppCompRepository applicationComponentRepository;
    @InjectMocks
    private AppCompService appCompService;

    private Application mockApp = new Application();

    private Component mockComp = new Component();

    private Customer mockCustomer = new Customer();

    private Set<Application> applications = new HashSet<>();

    private Set<Component> components = new HashSet<>();

    private AppComp mockApplicationComponent = new AppComp();

    private List<AppComp> mockApplicationComponentList = new ArrayList<>();


    @BeforeEach
    public void setUp() {

        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        mockComp.setId(1L);
        mockComp.setComponentName("Comp 1");
        mockComp.setAuditInfo(auditInfo);
        components.add(mockComp);

        mockApp.setId(1L);
        mockApp.setName("App 1");
        mockApp.setAuditInfo(auditInfo);
        applications.add(mockApp);

    }

    @Test
    public void test_linkAppToComp() {

        mockCustomer.setId(1L);
        Application app2 = new Application();
        app2.setId(2L);
        app2.setName("app 2");
        applications.add(app2);

        Component comp2 = new Component();
        comp2.setId(2L);
        comp2.setComponentName("comp 2");
        components.add(comp2);

        mockCustomer.setApplications(applications);
        mockCustomer.setComponents(components);

        mockApplicationComponent.setApplication(mockApp);
        mockApplicationComponent.setComponent(mockComp);

        when(applicationComponentRepository.save(mockApplicationComponent)).thenReturn(mockApplicationComponent);
        when(applicationComponentRepository.findByCustomerId(mockCustomer.getId())).thenReturn(mockApplicationComponentList);

        appCompService.linkAppToComp(mockApp, mockComp, "test descritpion", mockCustomer.getId());

        verify(applicationComponentRepository, times(1)).save(eq(mockApplicationComponent));

    }
}
