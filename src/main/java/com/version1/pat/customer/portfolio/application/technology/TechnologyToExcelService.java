package com.version1.pat.customer.portfolio.application.technology;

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
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TechnologyToExcelService {

    protected static final int HEADER_ROW_POSITION = 0;

    protected SXSSFSheet writeSheet;

    protected XSSFSheet readSheet;

    protected Integer rowIndex = 1;

    protected Map<String, Integer> headers;

    private Row row;

    private Map<ExcelColumn, Member> excelColumnsFieldMap;
    private Set<ExcelColumn> excelColumns;


    public SXSSFWorkbook writeTechnologiesToExcel(Customer customer, SXSSFWorkbook workbook) throws Exception {
        log.info("Entered into writeTechnologiesToExcel service method for customer " + customer.getId());
        this.writeSheet = workbook.getSheet(SheetType.TECHNOLOGY.getSheetName());
        if (this.writeSheet != null) {
            this.writeSheet.setRandomAccessWindowSize(100);
            this.readSheet = writeSheet.getWorkbook().getXSSFWorkbook().getSheet(SheetType.TECHNOLOGY.getSheetName());
            mapHeaderColumnPositions();
            mapExcelColumnsFromTechnologiesSheet();
            List<Technology> technologyList = customer.getApplications()
                    .stream()
                    .filter(application -> application.getTechnologies() != null)
                    .flatMap(application -> application.getTechnologies().stream()).sorted(Comparator.comparing(Technology::getId))
                    .collect(Collectors.toList());

            technologyList.forEach(technology -> {
                row = getRow(readSheet);
                writeRow(row, technology);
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

    void mapExcelColumnsFromTechnologiesSheet() {
        this.excelColumnsFieldMap = new HashMap<>();
        for (Field field : getEntityClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(ExcelColumn.class)) {
                field.setAccessible(true);
                this.excelColumnsFieldMap.put(field.getAnnotation(ExcelColumn.class), field);
            }
        }

        for(Method method : getEntityClass().getDeclaredMethods()) {
            if(method.isAnnotationPresent(ExcelColumn.class)) {
                method.setAccessible(true);
                this.excelColumnsFieldMap.put(method.getDeclaredAnnotation(ExcelColumn.class), method);
            }
        }

        this.excelColumns = excelColumnsFieldMap.keySet();
    }

    private void writeRow(Row row, Technology technology) {
        for (ExcelColumn column : excelColumns) {
            try {
                Member member = excelColumnsFieldMap.get(column);
                var value = member instanceof Field ? ((Field)member).get(technology) : ((Method)member).invoke(technology);
                POIUtils.setCellValue(row, headers.get(column.name()), value);
            } catch (Exception e) {
                log.error("Exception in writeRow for column " + column.name() + ": " + e.getMessage(), e);
                throw new ApiException("Exception in writeRow for column " + column.name() + ": " + e.getMessage());
            }
        }
    }

    Class getEntityClass() {
        return Technology.class;
    }
}
