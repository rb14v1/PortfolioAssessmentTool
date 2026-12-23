package com.version1.pat.customer.migration;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.config.CustomerConfig;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationService;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentService;
import com.version1.pat.customer.portfolio.excel.SheetType;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureService;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.FileInputStream;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MigrationToExcelServiceTest {

    @Mock
    private ApplicationService applicationService;

    @Mock
    private InfrastructureService infrastructureService;

    @Mock
    private ComponentService componentService;

    @InjectMocks
    private MigrationToExcelService migrationToExcelService;

    private final AuditInfo auditInfo = new AuditInfo();

    private final Customer customer = new Customer();

    private final Application application = new Application();

    private final Infrastructure infrastructure = new Infrastructure();

    private final Component component = new Component();

    private final com.version1.pat.customer.config.CustomerConfig CustomerConfig = new CustomerConfig();

    @BeforeEach
    public void setup() {
        setupAuditInfo();
        setupCustomer();
        setupApplication();
        setupInfrastructure();
        setupComponent();
        setupCustomerConfig();
        ReflectionTestUtils.setField(migrationToExcelService, "template",  new ClassPathResource("Offline-Migration-Template.xlsx"));
    }

    @Test
    public void testWriteMigrationRecordsToExcel_AddRecordsNewTempFile() throws Exception {
        // Set customer sheet info
        customer.setApplications(Set.of(application));
        customer.setComponents(Set.of(component));
        customer.setInfrastructures(Set.of(infrastructure));
        customer.setCustomerConfigs(Set.of(CustomerConfig));

        XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream("src/main/resources/Offline-Migration-Template.xlsx"));

        when(applicationService.getUnlinkedApplicationsForMigration(customer.getId())).thenReturn(Arrays.asList(application));
        when(infrastructureService.getUnlinkedInfrastructuresForMigration(customer.getId())).thenReturn(Arrays.asList(infrastructure));
        when(componentService.getUnlinkedComponentsForMigration(customer.getId())).thenReturn(Arrays.asList(component));

        SXSSFWorkbook actual = migrationToExcelService.writeMigrationRecordsToExcel(customer.getId());

        verify(applicationService, times(1))
                .getUnlinkedApplicationsForMigration(eq(customer.getId()));
        verify(infrastructureService, times(1))
                .getUnlinkedInfrastructuresForMigration(eq(customer.getId()));
        verify(componentService, times(1))
                .getUnlinkedComponentsForMigration(eq(customer.getId()));

        // Records sheet unlinked application records
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.RECORDS.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Test Application", actual.getXSSFWorkbook().getSheet(SheetType.RECORDS.getSheetName()).getRow(1).getCell(2).toString());
        assertEquals("APPLICATION", actual.getXSSFWorkbook().getSheet(SheetType.RECORDS.getSheetName()).getRow(1).getCell(3).toString());

        // Records sheet unlinked infrastructure records
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.RECORDS.getSheetName()).getRow(2).getCell(1).toString());
        assertEquals("Test Infrastructure", actual.getXSSFWorkbook().getSheet(SheetType.RECORDS.getSheetName()).getRow(2).getCell(2).toString());
        assertEquals("INFRASTRUCTURE", actual.getXSSFWorkbook().getSheet(SheetType.RECORDS.getSheetName()).getRow(2).getCell(3).toString());

        // Records sheet unlinked component records
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.RECORDS.getSheetName()).getRow(3).getCell(1).toString());
        assertEquals("Test Component", actual.getXSSFWorkbook().getSheet(SheetType.RECORDS.getSheetName()).getRow(3).getCell(2).toString());
        assertEquals("COMPONENT", actual.getXSSFWorkbook().getSheet(SheetType.RECORDS.getSheetName()).getRow(3).getCell(3).toString());

    }

    private void setupAuditInfo(){
        auditInfo.setCreatedBy("Test user");
        auditInfo.setModifiedBy("Test user");
        auditInfo.setCreatedDate(LocalDateTime.MAX);
    }

    private void setupCustomer(){
        customer.setId(1L);
        customer.setCustomerName("Client");
        customer.setStatus("Review");
        customer.setComment("1 Week Notification");
        customer.setAuditInfo(auditInfo);
    }

    private void setupApplication(){
        application.setId(2L);
        application.setAuditInfo(auditInfo);
        application.setCustomer(customer);
        application.setAlias("Alias");
        application.setInScope(true);
        application.setName("Test Application");
        application.getEntityType();
    }

    private void setupInfrastructure(){
        infrastructure.setId(2L);
        infrastructure.setCustomer(customer);
        infrastructure.setEnvironment("Environment");
        infrastructure.setInScope(true);
        infrastructure.setName("Test Infrastructure");
        infrastructure.getEntityType();
    }

    private void setupComponent(){
        component.setId(2L);
        component.setCustomer(customer);
        component.setComponentName("Test Component");
        component.setDescription("Description");
        component.setEnvironment("Environment");
        component.setInScope(true);
        component.getEntityType();
    }

    private void setupCustomerConfig(){
        CustomerConfig.setId(2L);
        CustomerConfig.setCustomer(customer);
        CustomerConfig.setLabel("Test Customer Config");
    }

}
