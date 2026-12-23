package com.version1.pat.customer.migration;

import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationService;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentService;
import com.version1.pat.customer.portfolio.excel.POIUtils;
import com.version1.pat.customer.portfolio.excel.SheetType;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@Slf4j
public class MigrationToExcelService {

    protected static final int HEADER_ROW_POSITION = 0;

    protected SXSSFSheet writeSheet;

    protected XSSFSheet readSheet;

    protected Integer rowIndex = 1;

    protected Map<String, Integer> headers;

    private Row row;

    @Value("classpath:Offline-Migration-Template.xlsx")
    private Resource template;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private InfrastructureService infrastructureService;

    @Autowired
    private ComponentService componentService;


    public SXSSFWorkbook writeMigrationRecordsToExcel(Long customerId) throws Exception {
        log.info("Inside writeMigrationRecordsToExcel service method for customer " + customerId);
        SXSSFWorkbook workbook = new SXSSFWorkbook(new XSSFWorkbook(this.template.getInputStream()));
        this.writeSheet = workbook.getSheet(SheetType.RECORDS.getSheetName());
        this.writeSheet.setRandomAccessWindowSize(100);
        this.readSheet = writeSheet.getWorkbook().getXSSFWorkbook().getSheet(SheetType.RECORDS.getSheetName());
        mapHeaderColumnPositions();
        List<Application> unlikedApplications = applicationService.getUnlinkedApplicationsForMigration(customerId);
        List<Infrastructure> unlinkedInfrastructures = infrastructureService.getUnlinkedInfrastructuresForMigration(customerId);
        List<Component> unlikedComponents = componentService.getUnlinkedComponentsForMigration(customerId);

        unlikedApplications.forEach(application -> {
            row = getRow(readSheet);
            writeRow(application.getId(), getEntityIdPos(), application.getName(), getEntityNamePos(), application.getEntityType().toString(), getEntityTypePos());
            rowIndex++;
        });

        unlinkedInfrastructures.forEach(infrastructure -> {
            row = getRow(readSheet);
            writeRow(infrastructure.getId(), getEntityIdPos(), infrastructure.getName(), getEntityNamePos(), infrastructure.getEntityType().toString(), getEntityTypePos());
            rowIndex++;
        });

        unlikedComponents.forEach(component -> {
            row = getRow(readSheet);
            writeRow(component.getId(), getEntityIdPos(), component.getComponentName(), getEntityNamePos(), component.getEntityType().toString(), getEntityTypePos());
            rowIndex++;
        });

        rowIndex = 1;
        return workbook;
    }

    private Row getRow(XSSFSheet readSheet) {
        Row row = readSheet.getRow(rowIndex);
        if (row == null){
            row = readSheet.createRow(rowIndex);
        }
        return row;
    }

    void mapHeaderColumnPositions() {
        this.headers = new HashMap<>();
        log.debug("Entered mapHeaderColumnPositions for sheet " + readSheet.getSheetName());
        for (var cell : readSheet.getRow(HEADER_ROW_POSITION)) {
            log.trace("Checking if cell at index " + cell.getAddress() + " with value [" + cell.getStringCellValue() + "] is a managed cell.");
            headers.put(cell.getStringCellValue(), cell.getColumnIndex());
            log.trace("Found header column " + cell.getStringCellValue() + " at index " + cell.getColumnIndex());
        }
    }

    private void writeRow(Long entityId, Integer entityIdPos, String entityName, Integer entityNamePos, String entityType, Integer entityTypePos) {
        Row row = readSheet.getRow(rowIndex);
        if (row == null){
            row = readSheet.createRow(rowIndex);
        }
        POIUtils.setCellValue(row, entityIdPos, entityId);
        POIUtils.setCellValue(row, entityNamePos, entityName);
        POIUtils.setCellValue(row, entityTypePos, entityType);
    }

    Integer getEntityNamePos() {
        return this.headers.get("Entity Name");
    }

    Integer getEntityIdPos() {
        return this.headers.get("Entity Id");
    }

    Integer getEntityTypePos() {
        return this.headers.get("Entity Type");
    }
}
