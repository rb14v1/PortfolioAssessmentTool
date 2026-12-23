package com.version1.pat.customer.portfolio.application.technology;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.excel.SheetType;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.FileInputStream;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class TechnologyToExcelServiceTest {

    @InjectMocks
    private TechnologyToExcelService technologyToExcelService;

    private final AuditInfo auditInfo = new AuditInfo();

    private final Customer customer = new Customer();

    private Application application = new Application();
    private Application application1 = new Application();

    private Technology technology = new Technology();
    private Technology technology1 = new Technology();

    @BeforeEach
    public void setup() {
        setupAuditInfo();
        setupCustomer();
        setupApplication();
        setupTechnology();
        setupApplication1();
        setupTechnology1();
    }

    @Test
    public void testWriteTechnologiesToExcel() throws Exception {
        // Set customer sheet info
        customer.setApplications(Set.of(application,application1));
        application.setTechnologies(Set.of(technology));
        application1.setTechnologies(Set.of(technology1));

        SXSSFWorkbook workbook = new SXSSFWorkbook(new XSSFWorkbook(new FileInputStream("src/main/resources/Offline-Portfolio-Template.xlsx")));
        SXSSFWorkbook actual = technologyToExcelService.writeTechnologiesToExcel(customer, workbook);

        // technologies associated to application records
        assertEquals("1.0", actual.getXSSFWorkbook().getSheet(SheetType.TECHNOLOGY.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Tech1", actual.getXSSFWorkbook().getSheet(SheetType.TECHNOLOGY.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("1", actual.getXSSFWorkbook().getSheet(SheetType.TECHNOLOGY.getSheetName()).getRow(1).getCell(2).toString());
        assertEquals(application.getId(), (long) actual.getXSSFWorkbook().getSheet(SheetType.TECHNOLOGY.getSheetName()).getRow(1).getCell(6).getNumericCellValue());

        // technologies associated to application1 records
        assertEquals("2.0", actual.getXSSFWorkbook().getSheet(SheetType.TECHNOLOGY.getSheetName()).getRow(2).getCell(0).toString());
        assertEquals("Tech2", actual.getXSSFWorkbook().getSheet(SheetType.TECHNOLOGY.getSheetName()).getRow(2).getCell(1).toString());
        assertEquals("2", actual.getXSSFWorkbook().getSheet(SheetType.TECHNOLOGY.getSheetName()).getRow(2).getCell(2).toString());
        assertEquals(application1.getId(), (long) actual.getXSSFWorkbook().getSheet(SheetType.TECHNOLOGY.getSheetName()).getRow(2).getCell(6).getNumericCellValue());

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
        application.setName("A");
        application.setCustomer(customer);
        application.setAuditInfo(auditInfo);
    }

    private void setupTechnology(){
        technology.setName("Tech1");
        technology.setId(1L);
        technology.setVersion("1");
        technology.setApplication(application);
    }
    private void setupApplication1(){
        application1.setId(3L);
        application1.setName("B");
        application1.setCustomer(customer);
        application1.setAuditInfo(auditInfo);
    }

    private void setupTechnology1(){
        technology1.setName("Tech2");
        technology1.setId(2L);
        technology1.setVersion("2");
        technology1.setApplication(application1);
    }
}
