package com.version1.pat.customer.portfolio.datacentre;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.excel.POIUtils;
import com.version1.pat.customer.portfolio.excel.SheetType;
import com.version1.pat.util.ExcelColumn;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.util.*;

@Service
@Slf4j
public class DataCentreToExcelService {

    protected static final int HEADER_ROW_POSITION = 0;

    protected SXSSFSheet writeSheet;

    protected XSSFSheet readSheet;

    protected Integer rowIndex = 1;

    protected Map<String, Integer> headers;

    private Row row;

    private Map<ExcelColumn, Member> excelColumnsFieldMap;
    private Set<ExcelColumn> excelColumns;


    public SXSSFWorkbook writeDataCentresToExcel(Customer customer, SXSSFWorkbook workbook) throws Exception {
        log.info("Inside writeDataCentresToExcel service method for customer " + customer.getId());
        this.writeSheet = workbook.getSheet(SheetType.DATACENTRE.getSheetName());
        if (this.writeSheet != null) {
            this.writeSheet.setRandomAccessWindowSize(100);
            this.readSheet = writeSheet.getWorkbook().getXSSFWorkbook().getSheet(SheetType.DATACENTRE.getSheetName());
            mapHeaderColumnPositions();
            mapExcelColumnsFromDataCentresSheet();
            customer.getDataCenters().forEach(centre -> {
                row = getRow(readSheet);
                writeRow(row, centre);
                rowIndex++;
            });
            rowIndex = 1;
        }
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

    void mapExcelColumnsFromDataCentresSheet() {
        this.excelColumnsFieldMap = new HashMap<>();
        for (Field field : getEntityClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(ExcelColumn.class)) {
                field.setAccessible(true);
                this.excelColumnsFieldMap.put(field.getAnnotation(ExcelColumn.class), field);
            }
        }
        this.excelColumns = excelColumnsFieldMap.keySet();
    }

    private void writeRow(Row row, DataCentre dataCentre) {
        for (ExcelColumn column : excelColumns) {
            try {
                Member member = excelColumnsFieldMap.get(column);
                var value = ((Field)member).get(dataCentre);
                POIUtils.setCellValue(row, headers.get(column.name()), value);
            } catch (Exception e) {
                log.error("Exception in writeRow for column " + column.name() + ": " + e.getMessage(), e);
                throw new ApiException("Exception in writeRow for column " + column.name() + ": " + e.getMessage());
            }
        }
    }

    Class getEntityClass() {
        return DataCentre.class;
    }
}
