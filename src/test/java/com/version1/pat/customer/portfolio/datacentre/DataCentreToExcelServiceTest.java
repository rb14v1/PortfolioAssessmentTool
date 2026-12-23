package com.version1.pat.customer.portfolio.datacentre;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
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
public class DataCentreToExcelServiceTest {

    @InjectMocks
    private DataCentreToExcelService dataCentreToExcelService;

    private final AuditInfo auditInfo = new AuditInfo();

    private final Customer customer = new Customer();

    private final DataCentre dataCentre = new DataCentre();

    @BeforeEach
    public void setup() {
        setupAuditInfo();
        setupCustomer();
        setupDataCentre();
    }

    @Test
    public void testWriteDataCentresToExcel() throws Exception {
        // Set customer sheet info
        customer.setDataCenters(Set.of(dataCentre));
        SXSSFWorkbook workbook = new SXSSFWorkbook(new XSSFWorkbook(new FileInputStream("src/main/resources/Offline-Portfolio-Template.xlsx")));
        SXSSFWorkbook actual = dataCentreToExcelService.writeDataCentresToExcel(customer, workbook);

        // dataCentres sheet records
        assertEquals("1.0", actual.getXSSFWorkbook().getSheet(SheetType.DATACENTRE.getSheetName()).getRow(1).getCell(0).toString());
        assertEquals("Centre1", actual.getXSSFWorkbook().getSheet(SheetType.DATACENTRE.getSheetName()).getRow(1).getCell(1).toString());
        assertEquals("Location1", actual.getXSSFWorkbook().getSheet(SheetType.DATACENTRE.getSheetName()).getRow(1).getCell(2).toString());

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

    private void setupDataCentre(){
        dataCentre.setName("Centre1");
        dataCentre.setId(1L);
        dataCentre.setLocation("Location1");
    }

}
