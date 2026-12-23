package com.version1.pat.customer.portfolio.link_tables.appinfra;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.application.*;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppInfraServiceTest {
    @Mock
    private AppInfraRepository applicationInfrastructureRepository;
    @InjectMocks
    private AppInfraService appInfraService;

    private Application mockApp = new Application();
    private Infrastructure mockInfra = new Infrastructure();

    private Customer mockCustomer = new Customer();

    private Set<Application> applications = new HashSet<>();

    private Set<Infrastructure> infrastructures = new HashSet<>();

    private AppInfra mockApplicationInfrastructure = new AppInfra();

    private List<AppInfra> mockApplicationInfrastructureList = new ArrayList<>();


    @BeforeEach
    public void setUp() {

        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy("Daniel Lilburn");

        mockInfra.setId(1L);
        mockInfra.setName("Infra 1");
        mockInfra.setAuditInfo(auditInfo);
        infrastructures.add(mockInfra);

        mockApp.setId(1L);
        mockApp.setName("App 1");
        mockApp.setAuditInfo(auditInfo);
        applications.add(mockApp);

    }

    @Test
    public void test_linkAppToInfra() {

        mockCustomer.setId(1L);
        Application app = new Application();
        app.setId(2L);
        app.setName("app 2");
        applications.add(app);

        Infrastructure infra = new Infrastructure();
        infra.setId(2L);
        infra.setName("infra 2");
        infrastructures.add(infra);

        mockCustomer.setApplications(applications);
        mockCustomer.setInfrastructures(infrastructures);

        mockApplicationInfrastructure.setApplication(mockApp);
        mockApplicationInfrastructure.setInfrastructure(mockInfra);

        when(applicationInfrastructureRepository.save(mockApplicationInfrastructure)).thenReturn(mockApplicationInfrastructure);
        when(applicationInfrastructureRepository.findByCustomerId(mockCustomer.getId())).thenReturn(mockApplicationInfrastructureList);

        appInfraService.linkAppToInfra(mockApp, mockInfra, "test descritpion", mockCustomer.getId());

        verify(applicationInfrastructureRepository, times(1)).save(eq(mockApplicationInfrastructure));

    }

}