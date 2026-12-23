package com.version1.pat.customer.portfolio.excel;

import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.config.CustomerConfig;
import com.version1.pat.customer.portfolio.application.technology.TechnologyToExcelService;
import com.version1.pat.customer.portfolio.datacentre.DataCentreToExcelService;
import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompId;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompRepository;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraRepository;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.datacentre.DataCentre;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.documents.DocumentStatus;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompId;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompRepository;
import com.version1.pat.notifications.NotificationsService;
import com.version1.pat.util.DateUtils;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;


@ExtendWith(MockitoExtension.class)
class PortfolioToExcelServiceTest {

    @Mock
    private DocumentService documentService;

    @Mock
    private AppInfraRepository applicationInfrastructureRepository;

    @Mock
    private AppCompRepository applicationComponentRepository;

    @Mock
    private InfraCompRepository infrastructureComponentRepository;

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private NotificationsService notificationsService;

    @Mock
    private DataCentreToExcelService dataCentreToExcelService;

    @Mock
    private TechnologyToExcelService technologyToExcelService;

    @InjectMocks
    private PortfolioToExcelService portfolioToExcelService;

    private final AuditInfo auditInfo = new AuditInfo();
    private final Customer customer = new Customer();

    private final Application application = new Application();
    private final Infrastructure infrastructure = new Infrastructure();
    private final Component component = new Component();
    private final Dependency dependency = new Dependency();

    private final AppInfra applicationInfrastructure = new AppInfra();

    private final Set<AppInfra> applicationInfrastructureSet = new HashSet<>();

    private final AppComp applicationComponent = new AppComp();

    private final InfraComp infrastructureComponent = new InfraComp();

    private final Document document  = new Document();
    private final CustomerConfig CustomerConfig = new CustomerConfig();

    private final List<LinkRecord> air = new ArrayList<>();
    private final List<LinkRecord> acr = new ArrayList<>();
    private final List<LinkRecord> adr = new ArrayList<>();

    private final List<LinkRecord> icr = new ArrayList<>();

    private final String RECORDS_EXAMPLE = "src/test/resources/PortfolioToExcelRecordsExample.xlsx";
    private final List<String> SHEETS = Arrays.asList("Doc Control", "Reference Model", "Lookups", "Applications",
            "Infrastructures", "Components", "Dependencies", "DataCentres","Technologies", "Application-Infrastructures",
            "Application-Components", "Application-Dependencies", "Infrastructure-Components", "Input Data sheets-->");

    @BeforeEach
    public void setup() {
        setupAuditInfo();
        setupCustomer();
        setupApplication();
        setupInfrastructure();
        setupComponent();
        setupDependency();
        setupDocument();
        setupCustomerConfig();
        setupLinkRecords();
    }

    @Test
    public void testContext() {
        assertNotNull(documentService);
        assertNotNull(applicationInfrastructureRepository);
        assertNotNull(applicationComponentRepository);
        assertNotNull(applicationRepository);
        assertNotNull(infrastructureComponentRepository);
    }

    /**
     * Tests when UploadedCustomerDoc is not present and will use the template file.
     * Additionally, add new mock objects to file.
     */
    @Test
    public void testWriteCustomerToExcel_AddRecordsNewTempFile() throws Exception {
        // Hit updateUsingTemplate
        document.setDocumentType("application");

        // Set customer sheet info
        customer.setApplications(Set.of(application));
        customer.setComponents(Set.of(component));
        customer.setDependencies(Set.of(dependency));
        customer.setInfrastructures(Set.of(infrastructure));
        customer.setDocuments(Set.of(document));
        customer.setCustomerConfigs(Set.of(CustomerConfig));

        XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream("src/main/resources/Offline-Portfolio-Template.xlsx"));

        when(documentService.downloadWorkbook(customer)).thenReturn(workbook);
        when(applicationInfrastructureRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(air);
        when(applicationComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(acr);
        when(applicationRepository.findAppDependencyLinkRecordsByCustomerId(customer.getId())).thenReturn(adr);
        when(infrastructureComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(icr);

        SXSSFWorkbook actual = portfolioToExcelService.writePortfolioToExcel(customer);

        verify(documentService, times(1))
                .downloadWorkbook(eq(customer));
        verify(applicationInfrastructureRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationComponentRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationRepository, times(1))
                .findAppDependencyLinkRecordsByCustomerId(eq(customer.getId()));
        verify(infrastructureComponentRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));

        // Test Sheet Names
        for (int i = 0; i < SHEETS.size(); i++) {
            assertEquals(SHEETS.get(i), actual.getSheetAt(i).getSheetName());
        }

        // Application Content
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Second Application", actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Application Group", actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(3).toString());

        // Infrastructure Content
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Test Infrastructure", actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Environment", actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(1).getCell(3).toString());

        // Component Content
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Component Type", actual.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Comments", actual.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(4).toString());

        // Dependency Content
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Test Dependency Type", actual.getXSSFWorkbook().getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Direction", actual.getXSSFWorkbook().getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(1).getCell(3).toString());

    }

    /**
     * Tests when UploadedCustomerDoc is present and will remove existing rows.
     * Additionally, will add new mock objects to file.
     */
    @Test
    public void testWriteCustomerToExcel_RemoveAndAddRecordsExistingFile() throws Exception {

        // Set customer sheet info
        customer.setApplications(Set.of(application));
        customer.setComponents(Set.of(component));
        customer.setDependencies(Set.of(dependency));
        customer.setInfrastructures(Set.of(infrastructure));
        customer.setDocuments(Set.of(document));
        customer.setCustomerConfigs(Set.of(CustomerConfig));

        XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream("src/test/resources/PortfolioToExcelRemovalTest.xlsx"));

        when(documentService.downloadWorkbook(customer)).thenReturn(workbook);
        when(applicationInfrastructureRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(air);
        when(applicationComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(acr);
        when(applicationRepository.findAppDependencyLinkRecordsByCustomerId(customer.getId())).thenReturn(adr);
        when(infrastructureComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(icr);

        SXSSFWorkbook actual = portfolioToExcelService.writePortfolioToExcel(customer);

        verify(documentService, times(1))
                .downloadWorkbook(eq(customer));
        verify(applicationInfrastructureRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationComponentRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationRepository, times(1))
                .findAppDependencyLinkRecordsByCustomerId(eq(customer.getId()));
        verify(infrastructureComponentRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));

        // Test Sheet Names
        for (int i = 0; i < SHEETS.size(); i++) {
            assertEquals(SHEETS.get(i), actual.getSheetAt(i).getSheetName());
        }

        // New Record
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(2).getCell(0).toString());
        assertEquals("Second Application",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(2).getCell(1).toString());
        assertEquals("Application Group",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(2).getCell(3).toString());

        // Application Infrastructure Content
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_INFRASTRUCTURES.getSheetName()).getRow(1).getCell(0)
                        .toString());
        assertEquals("Test Infrastructure",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_INFRASTRUCTURES.getSheetName()).getRow(1).getCell(1)
                        .toString());
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_INFRASTRUCTURES.getSheetName()).getRow(1).getCell(2)
                        .toString());
        assertEquals("Test Application",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_INFRASTRUCTURES.getSheetName()).getRow(1).getCell(3)
                        .toString());

        assertEquals(1,
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_INFRASTRUCTURES.getSheetName()).getLastRowNum());

        // Application Component Content
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_COMPONENTS.getSheetName()).getRow(1).getCell(0)
                        .toString());
        assertEquals("Test Component Name",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_COMPONENTS.getSheetName()).getRow(1).getCell(1)
                        .toString());
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_COMPONENTS.getSheetName()).getRow(1).getCell(2)
                        .toString());
        assertEquals("Test Application",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_COMPONENTS.getSheetName()).getRow(1).getCell(3)
                        .toString());

        assertEquals(1,
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_COMPONENTS.getSheetName()).getLastRowNum());

        // Application Dependency Content
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_DEPENDENCIES.getSheetName()).getRow(1).getCell(0)
                        .toString());
        assertEquals("Test Dependency",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_DEPENDENCIES.getSheetName()).getRow(1).getCell(1)
                        .toString());
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_DEPENDENCIES.getSheetName()).getRow(1).getCell(2)
                        .toString());
        assertEquals("Test Application",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_DEPENDENCIES.getSheetName()).getRow(1).getCell(3)
                        .toString());

        assertEquals(1,
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_DEPENDENCIES.getSheetName()).getLastRowNum());

        // Infrastructure Component Content
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getRow(1).getCell(0)
                        .toString());
        assertEquals("Test Component",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getRow(1).getCell(1)
                        .toString());
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getRow(1).getCell(2)
                        .toString());
        assertEquals("Test Infrastructure",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getRow(1).getCell(3)
                        .toString());

        assertEquals(1,
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getLastRowNum());
    }

    /**
     * Tests when UploadedCustomerDoc is present and based on v1Ref and will update existing rows.
     */
    @Test
    public void testWriteCustomerToExcel_UpdateRecords() throws Exception {

        // Set customer sheet info
        customer.setApplications(Set.of(setupExistingApplication()));
        customer.setComponents(Set.of(setupExistingComponent()));
        customer.setDependencies(Set.of(setupExistingDependency()));
        customer.setInfrastructures(Set.of(setupExistingInfrastructure()));
        customer.setDocuments(Set.of(document));
        customer.setCustomerConfigs(Set.of(CustomerConfig));

        XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream(RECORDS_EXAMPLE));

        when(documentService.downloadWorkbook(customer)).thenReturn(workbook);
        when(applicationInfrastructureRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(air);
        when(applicationComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(acr);
        when(applicationRepository.findAppDependencyLinkRecordsByCustomerId(customer.getId())).thenReturn(adr);
        when(infrastructureComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(icr);

        SXSSFWorkbook actual = portfolioToExcelService.writePortfolioToExcel(customer);

        verify(documentService, times(1))
                .downloadWorkbook(eq(customer));
        verify(applicationInfrastructureRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationComponentRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationRepository, times(1))
                .findAppDependencyLinkRecordsByCustomerId(eq(customer.getId()));
        verify(infrastructureComponentRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));

        // Test Sheet Names
        for (int i = 0; i < SHEETS.size(); i++) {
            assertEquals(SHEETS.get(i), actual.getSheetAt(i).getSheetName());
        }

        // Application Content
        assertEquals("1.0", actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("First App Name", actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Application Group",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(3).toString());
        assertEquals("Application Type",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(4).toString());

        // Infrastructure Content
        assertEquals("1.0",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Infra Test",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("ESX Host New",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(1).getCell(3).toString());

        // Component Content
        assertEquals("1.0",
                actual.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Database",
                actual.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Test Update",
                actual.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(4).toString());
        assertEquals("INDYPRD",
                actual.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(6).toString());

        // Dependency Content
        assertEquals("1.0",
                actual.getXSSFWorkbook().getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("dependency1",
                actual.getXSSFWorkbook().getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("D1",
                actual.getXSSFWorkbook().getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(1).getCell(11).toString());

        // Application Infrastructure Content
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_INFRASTRUCTURES.getSheetName()).getRow(1).getCell(0)
                        .toString());
        assertEquals("Test Infrastructure",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_INFRASTRUCTURES.getSheetName()).getRow(1).getCell(1)
                        .toString());
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_INFRASTRUCTURES.getSheetName()).getRow(1).getCell(2)
                        .toString());
        assertEquals("Test Application",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_INFRASTRUCTURES.getSheetName()).getRow(1).getCell(3)
                        .toString());

        assertEquals(1,
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_INFRASTRUCTURES.getSheetName()).getLastRowNum());

        // Application Component Content
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_COMPONENTS.getSheetName()).getRow(1).getCell(0)
                        .toString());
        assertEquals("Test Component Name",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_COMPONENTS.getSheetName()).getRow(1).getCell(1)
                        .toString());
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_COMPONENTS.getSheetName()).getRow(1).getCell(2)
                        .toString());
        assertEquals("Test Application",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_COMPONENTS.getSheetName()).getRow(1).getCell(3)
                        .toString());

        assertEquals(1,
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_COMPONENTS.getSheetName()).getLastRowNum());

        // Application Dependency Content
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_DEPENDENCIES.getSheetName()).getRow(1).getCell(0)
                        .toString());
        assertEquals("Test Dependency",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_DEPENDENCIES.getSheetName()).getRow(1).getCell(1)
                        .toString());
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_DEPENDENCIES.getSheetName()).getRow(1).getCell(2)
                        .toString());
        assertEquals("Test Application",
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_DEPENDENCIES.getSheetName()).getRow(1).getCell(3)
                        .toString());

        assertEquals(1,
                actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION_DEPENDENCIES.getSheetName()).getLastRowNum());


        // Infrastructure Component Content
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getRow(1).getCell(0)
                        .toString());
        assertEquals("Test Component",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getRow(1).getCell(1)
                        .toString());
        assertEquals("2.0",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getRow(1).getCell(2)
                        .toString());
        assertEquals("Test Infrastructure",
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getRow(1).getCell(3)
                        .toString());

        assertEquals(1,
                actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getLastRowNum());
    }

    /**
     * Tests when UploadedCustomerDoc is present and based on v1Ref and will update existing rows and add new mock objects to file.
     */
    @Test
    public void testWriteCustomerToExcel_UpdateAndAddRecords() throws Exception {

        // Set customer sheet info
        customer.setApplications(Set.of(setupExistingApplication(), application));
        customer.setComponents(Set.of(setupExistingComponent(), component));
        customer.setDependencies(Set.of(setupExistingDependency(), dependency));
        customer.setInfrastructures(Set.of(setupExistingInfrastructure(), infrastructure));
        customer.setDocuments(Set.of(document));
        customer.setCustomerConfigs(Set.of(CustomerConfig));

        XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream(RECORDS_EXAMPLE));

        when(documentService.downloadWorkbook(customer)).thenReturn(workbook);
        when(applicationInfrastructureRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(air);
        when(applicationComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(acr);
        when(applicationRepository.findAppDependencyLinkRecordsByCustomerId(customer.getId())).thenReturn(adr);
        when(infrastructureComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(icr);

        SXSSFWorkbook result = portfolioToExcelService.writePortfolioToExcel(customer);

        verify(documentService, times(1))
                .downloadWorkbook(eq(customer));
        verify(applicationInfrastructureRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationComponentRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationRepository, times(1))
                .findAppDependencyLinkRecordsByCustomerId(eq(customer.getId()));
        verify(infrastructureComponentRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));

        // Test Sheet Names
        for (int i = 0; i < SHEETS.size(); i++) {
            assertEquals(SHEETS.get(i), result.getSheetAt(i).getSheetName());
        }

        int colIndex = 0;
        // Application New Record
        assertEquals("2.0", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Second Application", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Second Description", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Application Group", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Application Type", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Bespoke", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Application Version", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Yes", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Comments / Notes", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Production", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("EMEA", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Alias", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Yes", extractResult(result, SheetType.APPLICATION, colIndex++));
        assertEquals("50.0", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("User Locations", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Very Low Criticality", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Data Classification", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Support Status", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Investment Tier", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Hosting Location", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Business Unit", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Billy Business Owner", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Technical Owner", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("250.0", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Amber", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Very High > 75% (150)", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Low < 25%", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Refactor", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("null", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Note", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Medium", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Medium Risk", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Method of IAM", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Yes", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Yes", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals(DateUtils.dateToString(DateUtils.stringToDate("31/12/2027")), extractResult(result, SheetType.APPLICATION, colIndex++));
        assertEquals("Impacted by Project", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("ISV Name", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("License Information", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Managed Service Provider", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Reasons Out Of Scope", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Business Benefit", extractResult(result, SheetType.APPLICATION,colIndex++));
        assertEquals("Derived Business Benefit", extractResult(result, SheetType.APPLICATION,colIndex++));

        colIndex = 0;
        // Infrastructure New Record
        assertEquals("2.0", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Test Infrastructure", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("VM Host", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Environment", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Machine Type", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("12.0", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Infrastructure Type", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Server Type", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Yes", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Comments", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Reason Out of Scope", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Description", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Hosting Location", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Technical Owner", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Support Group or Owner", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Server Owner", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Operating System", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Operating System Version", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals(DateUtils.dateToString(new Date()), extractResult(result,
                SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Support Status", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("Green", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Hypervisor", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("8.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Test Processor", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Actual Processor Utilisation", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("1.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("1.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("16.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("12.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Actual Memory Utilisation", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("5.5", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("4.1", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Actual Storage Utilisation", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("2.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("1.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("12.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Recommended Provider", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Recommended Region", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("12.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("IP Address", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("5.0", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("MAC Address", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Ready", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Cloud Readiness Issues", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("1.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("2.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("3.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("4.0", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Monthly Compute Cost (EUR)", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Monthly Storage Cost (EUR)", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Recommended Size", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Refactor", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Rehost", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Note", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("null", extractResult(result, SheetType.INFRASTRUCTURE, colIndex++));
        assertEquals("Infrastructure V1 Ref", extractResult(result, SheetType.INFRASTRUCTURE,colIndex++));
        assertEquals("External Ref", extractResult(result, SheetType.INFRASTRUCTURE,colIndex));

        // Component New Record
        int pos = 0;
        assertEquals("2.0", extractResult(result, SheetType.COMPONENT, pos++));
        assertEquals("Component Type", extractResult(result, SheetType.COMPONENT, pos++));
        assertEquals("Test Component Name", extractResult(result, SheetType.COMPONENT, pos++));
        assertEquals("Description", extractResult(result, SheetType.COMPONENT, pos++));
        assertEquals("Comments", extractResult(result, SheetType.COMPONENT, pos++));
        assertEquals("Database Instance Name", extractResult(result, SheetType.COMPONENT, pos++));
        assertEquals("Database Name", extractResult(result, SheetType.COMPONENT,pos++));
        assertEquals("ISV Name", extractResult(result, SheetType.COMPONENT,pos++));
        assertEquals("Component Technology", extractResult(result, SheetType.COMPONENT, pos++));
        assertEquals("Version", extractResult(result, SheetType.COMPONENT,pos++));
        assertEquals("Component Options Used", extractResult(result, SheetType.COMPONENT, pos++));
        assertEquals("Yes", extractResult(result, SheetType.COMPONENT,pos++));
        assertEquals("Environment", extractResult(result, SheetType.COMPONENT,pos++));
        assertEquals("Service Owner", extractResult(result, SheetType.COMPONENT,pos++));
        assertEquals("Support Contact", extractResult(result, SheetType.COMPONENT,pos++));
        assertEquals("1", extractResult(result, SheetType.COMPONENT, pos++));
        assertEquals(DateUtils.dateToString(new Date()),
                extractResult(result, SheetType.COMPONENT, pos++));
        assertEquals("Support Status", extractResult(result, SheetType.COMPONENT,pos++));
        assertEquals("Note", extractResult(result, SheetType.COMPONENT,21));


        // Dependency New Record
        assertEquals("2.0", extractResult(result, SheetType.DEPENDENCY,0));
        assertEquals("Test Dependency Type", extractResult(result, SheetType.DEPENDENCY,1));
        assertEquals("Dependent On", extractResult(result, SheetType.DEPENDENCY,2));
        assertEquals("Direction", extractResult(result, SheetType.DEPENDENCY,3));
        assertEquals("Frequency", extractResult(result, SheetType.DEPENDENCY,4));
        assertEquals("Volume", extractResult(result, SheetType.DEPENDENCY,5));
        assertEquals("Via", extractResult(result, SheetType.DEPENDENCY,6));
        assertEquals("Dependency Technology", extractResult(result, SheetType.DEPENDENCY,7));
        assertEquals("Comments", extractResult(result, SheetType.DEPENDENCY,8));

        // Update Test Rows
        assertEquals("Application Type", result.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(4).toString());
        assertEquals("ESX Host New", result.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(1).getCell(3).toString());
        assertEquals("INDYPRD", result.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(6).toString());
        assertEquals("D1", result.getXSSFWorkbook().getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(1).getCell(11).toString());
    }

    /**
     * Tests no content
     */
    @Test
    public void testWriteCustomerToExcelNull() {
        assertThrows(NullPointerException.class, () -> portfolioToExcelService.writePortfolioToExcel(customer));
    }

    @Test
    public void testForAdditionOfNewColumnsAndSheetsInExcelTemplate() throws IOException {

        XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream("src/main/resources/Offline-Portfolio-Template.xlsx"));

        //new sheet
        assertEquals("Infrastructure-Components", workbook.getSheet(SheetType.INFRASTRUCTURE_COMPONENTS.getSheetName()).getSheetName());

        //new column in application
        int pos = 30;
        assertEquals("System Recommended Migration Pattern", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Migration Pattern Reconciliation Notes", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());

        pos = 27;
        assertEquals("Technical Debt (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());

        pos = 42;
        assertEquals("Data Completeness (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("VM Ranking (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Interface Ranking (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("User Ranking (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Complexity (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Effort (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("RTO", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("RPO", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Availability SLA", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Associated Server or VM Count (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Associated Dependency Count (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Associated Db Count (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Associated Component Count (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Associated Total Storage Size (GB) (Derived)", workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(0).getCell(pos++).toString());

        //new column in infrastructure
        assertEquals("Server Type", workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(7).toString());

        pos = 21;
        assertEquals("Technical Debt (Derived)",  workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());

        pos = 11;
        assertEquals("Data Centre Id",  workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());

        pos = 26;
        assertEquals("Threads",  workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Sockets", workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        pos = 33;
        assertEquals("Actual Storage Utilisation (%)", workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("HDD Count", workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("SSD Count", workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Vm Up Time (hrs)", workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        pos = 38;
        assertEquals("Recommended Region", workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Recommended Up Time", workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("IP Address", workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("NIC Count", workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        pos = 53;
        assertEquals("System Recommended Migration Pattern",
                workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Migration Pattern Reconciliation Notes",
                workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Data Completeness (Derived)",
                workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("V1 Reference",
                workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("External Reference",
                workbook.getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(0).getCell(pos).toString());


        //new column in component
        pos = 18;
        assertEquals("Technical Debt (Derived)", workbook.getSheet(SheetType.COMPONENT.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Migration Pattern", workbook.getSheet(SheetType.COMPONENT.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("System Recommended Migration Pattern", workbook.getSheet(SheetType.COMPONENT.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Migration Pattern Reconciliation Notes", workbook.getSheet(SheetType.COMPONENT.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("Data Completeness (Derived)", workbook.getSheet(SheetType.COMPONENT.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("In Scope?", workbook.getSheet(SheetType.COMPONENT.getSheetName()).getRow(0).getCell(pos++).toString());

        //new column in dependency
        pos = 9;
        assertEquals("Data Completeness (Derived)", workbook.getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(0).getCell(pos++).toString());
        assertEquals("In Scope?", workbook.getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(0).getCell(pos++).toString());

    }

    /**
     * This test is to write existing entities data to excel which has some columns dropped or new columns were added up.
     */
    @Test
    public void testWriteCustomerToExcel_AddRecordsToUpdatedTemplateFile() throws Exception {
        document.setDocumentType("application");

        // Set customer sheet info
        customer.setApplications(Set.of(application));
        customer.setComponents(Set.of(component));
        customer.setDependencies(Set.of(dependency));
        customer.setInfrastructures(Set.of(infrastructure));
        customer.setDocuments(Set.of(document));
        customer.setCustomerConfigs(Set.of(CustomerConfig));

        XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream("src/test/resources/PortfolioToExcelWithUpdatedColumnsTest.xlsx"));

        when(documentService.downloadWorkbook(customer)).thenReturn(workbook);
        when(applicationInfrastructureRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(air);
        when(applicationComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(acr);
        when(applicationRepository.findAppDependencyLinkRecordsByCustomerId(customer.getId())).thenReturn(adr);
        when(infrastructureComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(icr);

        SXSSFWorkbook actual = portfolioToExcelService.writePortfolioToExcel(customer);

        verify(documentService, times(1))
                .downloadWorkbook(eq(customer));
        verify(applicationInfrastructureRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationComponentRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationRepository, times(1))
                .findAppDependencyLinkRecordsByCustomerId(eq(customer.getId()));
        verify(infrastructureComponentRepository, times(1))
                .findLinkRecordsByCustomerId(eq(customer.getId()));

        // Test Sheet Names
        for (int i = 0; i < SHEETS.size(); i++) {
            assertEquals(SHEETS.get(i), actual.getSheetAt(i).getSheetName());
        }

        // Application Content
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Second Application", actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Application Group", actual.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(3).toString());

        // Infrastructure Content
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Test Infrastructure", actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Environment", actual.getXSSFWorkbook().getSheet(SheetType.INFRASTRUCTURE.getSheetName()).getRow(1).getCell(3).toString());

        // Component Content
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Component Type", actual.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Comments", actual.getXSSFWorkbook().getSheet(SheetType.COMPONENT.getSheetName()).getRow(1).getCell(4).toString());

        // Dependency Content
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Test Dependency Type", actual.getXSSFWorkbook().getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Direction", actual.getXSSFWorkbook().getSheet(SheetType.DEPENDENCY.getSheetName()).getRow(1).getCell(3).toString());

    }

    @Test
    public void testWriteCustomerToExcel_RemoveAllRecordsWithoutIds() throws Exception {

        // Set customer sheet info
        customer.setApplications(Set.of(setupExistingApplicationForDelete(), application));
        customer.setComponents(Set.of(setupExistingComponentForDelete(), component));
        customer.setDependencies(Set.of(setupExistingDependencyForDelete(), dependency));
        customer.setInfrastructures(Set.of(setupExistingInfrastructureForDelete(), infrastructure));
        customer.setDocuments(Set.of(document));
        customer.setCustomerConfigs(Set.of(CustomerConfig));

        XSSFWorkbook workbook = new XSSFWorkbook(new FileInputStream("src/test/resources/PortfolioToExcelEntityRemovalTest.xlsx"));

        // Before deleting application row without id test
        assertEquals("App_removal_test",
                workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(1).getCell(1).toString());
        assertNull(workbook.getSheet(SheetType.APPLICATION.getSheetName()).getRow(2).getCell(1));

        when(documentService.downloadWorkbook(customer)).thenReturn(workbook);
        when(applicationInfrastructureRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(air);
        when(applicationComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(acr);
        when(applicationRepository.findAppDependencyLinkRecordsByCustomerId(customer.getId())).thenReturn(adr);
        when(infrastructureComponentRepository.findLinkRecordsByCustomerId(customer.getId())).thenReturn(icr);

        SXSSFWorkbook result = portfolioToExcelService.writePortfolioToExcel(customer);

        verify(documentService, times(1)).downloadWorkbook(eq(customer));
        verify(applicationInfrastructureRepository, times(1)).findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationComponentRepository, times(1)).findLinkRecordsByCustomerId(eq(customer.getId()));
        verify(applicationRepository, times(1)).findAppDependencyLinkRecordsByCustomerId(eq(customer.getId()));
        verify(infrastructureComponentRepository, times(1)).findLinkRecordsByCustomerId(eq(customer.getId()));

        // Test Sheet Names
        for (int i = 0; i < SHEETS.size(); i++) {
            assertEquals(SHEETS.get(i), result.getSheetAt(i).getSheetName());
        }

        //After delete
        assertEquals("Second Application",
                result.getXSSFWorkbook().getSheet(SheetType.APPLICATION.getSheetName()).getRow(2).getCell(1).toString());

    }

    private String extractResult(SXSSFWorkbook result, SheetType sheetType, Integer position){
        return String.valueOf(result.getXSSFWorkbook().getSheet(sheetType.getSheetName()).getRow(2).getCell(position));
    }

    private void setupAuditInfo(){
        auditInfo.setCreatedBy("Daniel Lilburn");
        auditInfo.setModifiedBy("Daniel RJ Lilburn");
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
        application.setExternalRef("Test External Reference");
        application.setV1Ref("A2");
        application.setCustomer(customer);
        application.setAlias("Alias");
        application.setAvailabilitySLA("active-active");
        application.setAverageSupportCallsPerMonth(250);
        application.setBusinessBenefit("Business Benefit");
        application.setBusinessBenefitDerived("Derived Business Benefit");
        application.setBusinessCriticality("Very Low Criticality");
        application.setBusinessOwner("Billy Business Owner");
        application.setBusinessUnit("Business Unit");
        application.setCategory("Bespoke");
        application.setComments("Comments / Notes");
        application.setComplexityDerived("Not Complex");
        application.setCustomised(true);
        application.setDataClassification("Data Classification");
        application.setDataCompletenessDerived(50);
        application.setDevEstimate("Very High > 75% (150)");
        application.setEffortDerived("Low < 25%");
        application.setHealthRAGDerived("Amber");
        application.setCustomised(true);
        application.setDescription("Second Description");
        application.setDocumentationAvailable(true);
        application.setEndOfLifeDate(DateUtils.stringToDate("31/12/2027"));
        application.setEnvironment("Production");
        application.setApplicationGroup("Application Group");
        application.setHostingLocation("Hosting Location");
        application.setIam("Method of IAM");
        application.setImpactedByProject("Impacted by Project");
        application.setInScope(true);
        application.setInterfaceRankingDerived("Interface Ranking");
        application.setInvestmentTier("Investment Tier");
        application.setIsvName("ISV Name");
        application.setLicenseInformation("License Information");
        application.setManagedServiceProvider("Managed Service Provider");
        application.setMigrationPattern("Refactor");
        application.setMigrationPatternReconciliationNotes("Note");
        application.setName("Second Application");
        application.setPriority("Medium");
        application.setPublicFacing(true);
        application.setReasonOutOfScope("Reasons Out Of Scope");
        application.setRegion("EMEA");
        application.setRpo("Zero");
        application.setRto("Zero");
        application.setSecurityRating("Medium Risk");
        application.setSupportStatus("Support Status");
        application.setTechnicalOwner("Technical Owner");
        application.setType("Application Type");
        application.setUserLocation("User Locations");
        application.setUserCount(50);
        application.setUserRankingDerived("User Ranking");
        application.setVersion("Application Version");
    }

    private void setupInfrastructure(){

        Infrastructure hostInfra = new Infrastructure();
        hostInfra.setId(12L);
        hostInfra.setName("Physical Machine");
        hostInfra.setMachineType("physical");

        DataCentre dataCentre = new DataCentre();
        dataCentre.setName("Demo Data Center");

        infrastructure.setId(2L);
        infrastructure.setExternalRef("External Ref");
        infrastructure.setV1Ref("Infrastructure V1 Ref");
        infrastructure.setCustomer(customer);
        infrastructure.setActualProcessorUtilization("Actual Processor Utilisation");
        infrastructure.setActualMemoryUtilization("Actual Memory Utilisation");
        infrastructure.setActualStorageUtilization("Actual Storage Utilisation");
        infrastructure.setHealthRAGDerived("Green");
        infrastructure.setCloudReadiness("Ready");
        infrastructure.setCloudReadinessIssues("Cloud Readiness Issues");
        infrastructure.setComments("Comments");
        infrastructure.setCores((short) 8);
        infrastructure.setDescription("Description");
        infrastructure.setEndOfSupportDate(new Date());
        infrastructure.setEnvironment("Environment");
        infrastructure.setHypervisor("Hypervisor");
        infrastructure.setInfrastructureType("Infrastructure Type");
        infrastructure.setInScope(true);
        infrastructure.setIpAddresses("IP Address");
        infrastructure.setMacAddress("MAC Address");
        infrastructure.setMachineType("Machine Type");
        infrastructure.setMonthlyComputeCost("Monthly Compute Cost (EUR)");
        infrastructure.setMonthlyStorageCost("Monthly Storage Cost (EUR)");
        infrastructure.setName("Test Infrastructure");
        infrastructure.setNicCount((short) 5);
        infrastructure.setHostingLocation("Hosting Location");
        infrastructure.setOperatingSystem("Operating System");
        infrastructure.setOperatingSystemVersion("Operating System Version");
        infrastructure.setRam(16);
        infrastructure.setUsedRam(12);
        infrastructure.setReasonOutOfScope("Reason Out of Scope");
        infrastructure.setRecommendedSize("Recommended Size");
        infrastructure.setServerOwner("Server Owner");
        infrastructure.setStorage(new BigDecimal("5.5"));
        infrastructure.setUsedStorage(new BigDecimal("4.1"));
        infrastructure.setSupportGroup("Support Group or Owner");
        infrastructure.setSupportStatus("Support Status");
        infrastructure.setTechnicalOwner("Technical Owner");
        infrastructure.setTier1StorageCount((short) 1);
        infrastructure.setTier2StorageCount((short) 2);
        infrastructure.setTier3StorageCount((short) 3);
        infrastructure.setTier4StorageCount((short) 4);
        infrastructure.setVmHost("VM Host");
        infrastructure.setServerType("Server Type");
        infrastructure.setRecommendedProvider("Recommended Provider");
        infrastructure.setRecommendedRegion("Recommended Region");
        infrastructure.setRecommendedSize("Recommended Size");
        infrastructure.setRecommendedUpTime(12);
        infrastructure.setSsdCount((short) 1);
        infrastructure.setHddCount((short) 2);
        infrastructure.setRunningTimeHrsPerDay(12);
        infrastructure.setHost(hostInfra);
        infrastructure.setDataCentre(dataCentre);
        infrastructure.setProcessor("Test Processor");
        infrastructure.setThreads((short) 1);
        infrastructure.setSockets(1);
        infrastructure.setMigrationPattern("Refactor");
        infrastructure.setMigrationPatternDerived("Rehost");
        infrastructure.setMigrationPatternReconciliationNotes("Note");
    }

    private void setupComponent(){
        component.setId(2L);
        component.setExternalRef("External Reference");
        component.setV1Ref("Component V1 Ref");
        component.setCustomer(customer);
        component.setClustered(true);
        component.setComments("Comments");
        component.setComponentName("Test Component Name");
        component.setComponentOptionUsed("Component Options Used");
        component.setComponentTechnology("Component Technology");
        component.setComponentType("Component Type");
        component.setDatabaseInstanceName("Database Instance Name");
        component.setDatabaseName("Database Name");
        component.setDatabaseSize(BigDecimal.valueOf(1));
        component.setDescription("Description");
        component.setEnvironment("Environment");
        component.setEndOfSupportDate(new Date());
        component.setExternalRef("External Reference");
        component.setHealthRAGDerived("Green");
        component.setIsvName("ISV Name");
        component.setServiceOwner("Service Owner");
        component.setSupportContact("Support Contact");
        component.setSupportStatusDerived("Support Status");
        component.setVersion("Version");
        component.setMigrationPatternReconciliationNotes("Note");
    }

    private void setupDependency(){
        dependency.setId(2L);
        dependency.setExternalRef("External Ref");
        dependency.setV1Ref("Dependency V1 Ref");
        dependency.setCustomer(customer);
        dependency.setComments("Comments");
        dependency.setDependencyTechnology("Dependency Technology");
        dependency.setDependencyType("Test Dependency Type");
        dependency.setDependentOn("Dependent On");
        dependency.setDirection("Direction");
        dependency.setFrequency("Frequency");
        dependency.setVia("Via");
        dependency.setVolume("Volume");
    }

    private void setupDocument(){
        document.setId(2L);
        document.setDocumentStatus(DocumentStatus.IN_PROGRESS);
        document.setCustomer(customer);
        document.setDocumentType("customer-data");
    }

    private void setupCustomerConfig(){
        CustomerConfig.setId(2L);
        CustomerConfig.setCustomer(customer);
        CustomerConfig.setLabel("Test Customer Config");
    }

    private void setupLinkRecords(){
        applicationInfrastructure.setInfrastructure(infrastructure);
        applicationInfrastructure.setApplication(application);
        applicationInfrastructure.setId(new AppInfraId(application.getId(), infrastructure.getId()));
        applicationInfrastructureRepository.save(applicationInfrastructure);
        applicationInfrastructureSet.add(applicationInfrastructure);
        applicationComponent.setComponent(component);
        applicationComponent.setApplication(application);
        applicationComponent.setId(new AppCompId(application.getId(), component.getId()));
        application.setComponents(Set.of(applicationComponent));
        application.setInfrastructures(applicationInfrastructureSet);
        application.setDependencies(Set.of(dependency));

        dependency.setApplication(application);

        infrastructureComponent.setComponent(component);
        infrastructureComponent.setInfrastructure(infrastructure);
        infrastructureComponent.setId(new InfraCompId(component.getId(), infrastructure.getId()));

        component.setApplications(Set.of(applicationComponent));
        component.setInfrastructures(Set.of(infrastructureComponent));

        infrastructure.setApplications(applicationInfrastructureSet);
        infrastructure.setComponents(Set.of(infrastructureComponent));

        air.add(new LinkRecord() {
            @Override
            public Long getLinkedFromId() {
                return 2L;
            }

            @Override
            public String getLinkedFromName() {
                return "Test Infrastructure";
            }

            @Override
            public Long getLinkedToId() {
                return 2L;
            }

            @Override
            public String getLinkedToName() {
                return "Test Application";
            }
        });

        acr.add(new LinkRecord() {
            @Override
            public Long getLinkedFromId() {
                return 2L;
            }

            @Override
            public String getLinkedFromName() {
                return "Test Component Name";
            }

            @Override
            public Long getLinkedToId() {
                return 2L;
            }

            @Override
            public String getLinkedToName() {
                return "Test Application";
            }
        });

        adr.add(new LinkRecord() {
            @Override
            public Long getLinkedFromId() {
                return 2L;
            }

            @Override
            public String getLinkedFromName() {
                return "Test Dependency";
            }

            @Override
            public Long getLinkedToId() {
                return 2L;
            }

            @Override
            public String getLinkedToName() {
                return "Test Application";
            }
        });

        icr.add(new LinkRecord() {
            @Override
            public Long getLinkedFromId() {
                return 2L;
            }

            @Override
            public String getLinkedFromName() {
                return "Test Component";
            }

            @Override
            public Long getLinkedToId() {
                return 2L;
            }

            @Override
            public String getLinkedToName() {
                return "Test Infrastructure";
            }
        });


    }

    private Application setupExistingApplicationForDelete(){
        Application existingApplication = new Application();
        existingApplication.setName("App_removal_test");
        existingApplication.setDescription("First Description");
        return existingApplication;
    }

    private Infrastructure setupExistingInfrastructureForDelete(){
        Infrastructure existingInfrastructures = new Infrastructure();
        existingInfrastructures.setName("Infra_removal_test");
        existingInfrastructures.setComments("Test Update");
        return existingInfrastructures;
    }

    private Component setupExistingComponentForDelete(){
        Component existingComponent = new Component();
        existingComponent.setComponentName("Component_removal_test");
        existingComponent.setComments("Test Update");
        return existingComponent;
    }

    private Dependency setupExistingDependencyForDelete(){
        Dependency existingDependency = new Dependency();
        existingDependency.setDependentOn("Dependency_removal_test");
        existingDependency.setComments("Test Update");
        return existingDependency;
    }

    private Application setupExistingApplication(){
        Application existingApplication = new Application();
        existingApplication.setId(1L);
        existingApplication.setV1Ref("A1");
        existingApplication.setName("First App Name");
        existingApplication.setDescription("First Description");
        return existingApplication;
    }

    private Infrastructure setupExistingInfrastructure(){
        Infrastructure existingInfrastructures = new Infrastructure();
        existingInfrastructures.setId(1L);
        existingInfrastructures.setV1Ref("I1");
        existingInfrastructures.setName("Infra Test");
        existingInfrastructures.setComments("Test Update");
        return existingInfrastructures;
    }

    private Component setupExistingComponent(){
        Component existingComponent = new Component();
        existingComponent.setId(1L);
        existingComponent.setV1Ref("C1");
        existingComponent.setComponentName("INDYPRD");
        existingComponent.setComments("Test Update");
        return existingComponent;
    }

    private Dependency setupExistingDependency(){
        Dependency existingDependency = new Dependency();
        existingDependency.setId(1L);
        existingDependency.setV1Ref("D1");
        existingDependency.setDependencyType("dependency1");
        existingDependency.setComments("Test Update");
        return existingDependency;
    }
}