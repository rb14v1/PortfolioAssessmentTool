package com.version1.pat.customer.portfolio.excel;

import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.Entity;
import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.util.ExcelColumn;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.util.CollectionUtils;

@Slf4j
abstract class EntitySheetUpdater extends SheetUpdater {

    private Integer v1RefCellPosition;
    private Map<ExcelColumn, Member> excelColumnsFieldMap;
    private Set<ExcelColumn> excelColumns;

    public EntitySheetUpdater(SXSSFWorkbook workbook, Customer customer, SheetType sheetType) {
        super(workbook, customer,sheetType);

        this.mapExcelColumnsFromRelatedEntity();
        this.mapHeaderColumnPositions();

        if (CollectionUtils.isEmpty(headers)) {
            log.error("Unable to read sheet headers on sheet " + sheetType + " for customer " + customer.getId());
        }

        this.v1RefCellPosition = headers.get("V1 Reference");
        if (v1RefCellPosition == -1) {
            log.error("No V1 Reference set on sheet " + sheetType + " for customer " + customer.getId());
        }
    }

    /**
     * Update one of the 4 core sheets
     */
    void updateUsingTemplate() throws IllegalAccessException {
        addNewRowsToSheet(getEntities());
    }

    /**
     * Handle the scenario where a file has been uploaded and that should be used as the basis for the download
     */
    void updateUsingLastUploadedFile() throws IllegalAccessException {
        List<Entity> matchedRecords = new ArrayList<>();
        List<Row> rowsToRemove = new ArrayList<>();
        for (Row row : readSheet) {
            if (row.getRowNum() == HEADER_ROW_POSITION)
                continue;

            if (row.getCell(v1RefCellPosition) == null)
                break;

            String v1Ref = row.getCell(v1RefCellPosition).getStringCellValue();
            if (v1Ref != null) {
                Optional<? extends Entity> relatedEntity = getEntities().stream().filter(entity -> v1Ref.equals(entity.getV1Ref())).findFirst();

                if (relatedEntity.isEmpty()) {
                    log.info("Record with V1 Reference " + v1Ref + " no longer exists on DB. Removing from " + sheetType + " sheet");
                    rowsToRemove.add(row);
                } else {
                    log.info("Updating existing row with V1 Reference " + v1Ref + " with latest data from database for " + sheetType + " sheet");
                    writeRow(row, relatedEntity.get());
                    matchedRecords.add(relatedEntity.get());
                }
            }
            rowIndex++;
        }

        log.info("Matched " + matchedRecords.size() + " records on " + sheetType + " sheet.");

        log.info("Removing " + rowsToRemove.size() + " rows from sheet " + sheetType);
        rowsToRemove.stream().forEach(row -> readSheet.removeRow(row));
        rowIndex -= rowsToRemove.size();

        Set<? extends Entity> unmatchedRecords = getEntities().stream().filter(entity -> matchedRecords.contains(entity) == false).collect(Collectors.toSet());
        if (unmatchedRecords.size() > 0)
            addNewRowsToSheet(unmatchedRecords);
    }

    /**
     * Adds a new row (for either template or last uploaded), by finding all @ExcelColumn values on specified entity
     */
    private void addNewRowsToSheet(Set<? extends Entity> newRows) throws IllegalAccessException {
        log.info("Entered addNewRowsToSheet. Adding " + newRows.size() + " new record(s), starting at row " + rowIndex + " for sheet " + sheetType);
        for (var entity : newRows) {
            log.trace("Adding new entity with V1 Reference " + entity.getV1Ref() + " to existing sheet");

            if(readSheet.getTables().size() > 0)
                increaseTableSize(readSheet.getTables().get(0), newRows.size());

            //TODO - how is the V1Ref set through the UI?
            Row row = readSheet.getRow(rowIndex);
            if (row == null){
                row = readSheet.createRow(rowIndex);
            }
            writeRow(row, entity);
            rowIndex++;
        }
    }

    /**
     * Utility method to write data for a row. Used for both scenarios (template and last uploaded file)
     */
    private void writeRow(Row row, Entity relatedEntity) throws IllegalAccessException {
        for (ExcelColumn column : excelColumns) {
            try {
                Member member = excelColumnsFieldMap.get(column);
                var value = member instanceof Field ? ((Field)member).get(relatedEntity) : ((Method)member).invoke(relatedEntity);
                if ( Optional.ofNullable(column.name()).filter(columnName -> columnName.equals("Id") && value == null).isPresent() ) {
                    removeRow(Arrays.asList(row));
                    break;
                }
                POIUtils.setCellValue(row, headers.get(column.name()), value);
            } catch (Exception e) {
                log.error("Exception in writeRow for column " + column.name() + ": " + e.getMessage(), e);
                throw new ApiException("Exception in writeRow for column " + column.name() + ": " + e.getMessage());
            }
        }
    }

    /**
     * Read the sheet headers and store their positions in a map
     */
    boolean isManagedColumn(Cell cell) {
        return this.excelColumns.stream().anyMatch(col -> col.name().equals(cell.getStringCellValue()));
    }

    private void mapExcelColumnsFromRelatedEntity() {
        this.excelColumnsFieldMap = new HashMap<>();
        mapExcelColumnsFromRelatedEntity(getEntityClass().getSuperclass());
        mapExcelColumnsFromRelatedEntity(getEntityClass());
        this.excelColumns = excelColumnsFieldMap.keySet();
    }

    private void mapExcelColumnsFromRelatedEntity(Class entityClass) {
        for (Field field : entityClass.getDeclaredFields()) {
            if (field.isAnnotationPresent(ExcelColumn.class)) {
                field.setAccessible(true);
                this.excelColumnsFieldMap.put(field.getAnnotation(ExcelColumn.class), field);
            }
        }

        for(Method method : entityClass.getDeclaredMethods()) {
            if(method.isAnnotationPresent(ExcelColumn.class)) {
                method.setAccessible(true);
                this.excelColumnsFieldMap.put(method.getDeclaredAnnotation(ExcelColumn.class), method);
            }
        }
    }

    abstract Set<? extends Entity> getEntities();

    abstract Class<? extends Entity> getEntityClass();
}
