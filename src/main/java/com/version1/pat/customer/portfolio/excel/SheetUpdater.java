package com.version1.pat.customer.portfolio.excel;

import com.version1.pat.customer.Customer;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.SpreadsheetVersion;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.AreaReference;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import org.apache.poi.xssf.usermodel.XSSFTable;
import org.openxmlformats.schemas.spreadsheetml.x2006.main.CTTableColumn;

@Slf4j
abstract class SheetUpdater {

    protected static final int HEADER_ROW_POSITION = 0;
    protected Customer customer;
    protected SXSSFSheet writeSheet;
    protected XSSFSheet readSheet;
    protected SheetType sheetType;
    protected Map<String, Integer> headers;
    protected Integer rowIndex = 1;

    SheetUpdater(SXSSFWorkbook workbook, Customer customer, SheetType sheetType) {
        this.customer = customer;
        this.sheetType = sheetType;
        this.writeSheet = workbook.getSheet(sheetType.getSheetName());
        this.writeSheet.setRandomAccessWindowSize(100);
        this.readSheet = writeSheet.getWorkbook().getXSSFWorkbook().getSheet(sheetType.getSheetName());
    }

    void update() throws IllegalAccessException {
        long startTime = Calendar.getInstance().getTime().getTime();

        log.info("Entered update for sheetType " + sheetType.name() + " and customer " + customer.getId());

        if (customer.getLastUploadedOfflinePortfolioDoc().isEmpty()) {
            log.info("Updating " + sheetType + " using template for customer " + customer.getId());
            updateUsingTemplate();
        } else {
            log.info("Updating " + sheetType + " using last uploaded for customer " + customer.getId());
            updateUsingLastUploadedFile();
        }

        long endTime = Calendar.getInstance().getTime().getTime();

        log.info("Finished writing " + (rowIndex - 1) + " records to sheet " + sheetType + " for customer " + customer.getId() + " in " + ((endTime - startTime) / 1000) + " seconds");
    }

    /**
     * Read the sheet headers and store their positions in a map
     */
    void mapHeaderColumnPositions() {
        this.headers = new HashMap<>();
        log.debug("Entered mapHeaderColumnPositions for sheet " + readSheet.getSheetName());

        for (var cell : readSheet.getRow(HEADER_ROW_POSITION)) {
            log.trace("Checking if cell at index " + cell.getAddress() + " with value [" + cell.getStringCellValue() + "] is a managed cell.");
            if (isManagedColumn(cell)) {
                headers.put(cell.getStringCellValue(), cell.getColumnIndex());
                log.trace("Found header column " + cell.getStringCellValue() + " at index " + cell.getColumnIndex());
            }
        }
    }

    void increaseTableSize(XSSFTable table, int size) {
        int lastTableRow = table.getEndCellReference().getRow();
        int totalsRowCount = table.getTotalsRowCount();
        int lastTableDataRow = lastTableRow - totalsRowCount;
        final int EXCEL_MAX_ROWS = 1048575;
        // we will add one row in table data
        if(lastTableDataRow + size < EXCEL_MAX_ROWS)
            lastTableRow += size;
        if(lastTableDataRow + size < EXCEL_MAX_ROWS)
            lastTableDataRow += size;

        // new table area plus n rows
        AreaReference newTableArea = new AreaReference(
            table.getStartCellReference(),
            new CellReference(
                lastTableRow,
                table.getEndCellReference().getCol()
            ),
            SpreadsheetVersion.EXCEL2007
        );

        XSSFSheet sheet = table.getXSSFSheet();
        XSSFRow row = sheet.getRow(lastTableDataRow);
        if (row == null)
            row = sheet.createRow(lastTableDataRow);
        int tableColNum = table.getStartCellReference().getCol();

        // copy cell styles to the new row from the row above
        XSSFRow rowAbove = sheet.getRow(lastTableDataRow - 1);
        if(rowAbove != null) {
            tableColNum = table.getStartCellReference().getCol();
            for (CTTableColumn tableCol : table.getCTTable().getTableColumns()
                .getTableColumnList()) {
                XSSFCell cellAbove = rowAbove.getCell(tableColNum);
                if (cellAbove != null) {
                    XSSFCellStyle styleAbove = cellAbove.getCellStyle();
                    XSSFCell cell = row.getCell(tableColNum);
                    if (cell == null) {
                        cell = row.createCell(tableColNum);
                    }
                    cell.setCellStyle(styleAbove);
                }
                tableColNum++;
            }
        }

        // set new table area
        table.setArea(newTableArea);

        // update table references
        table.updateReferences();

    }

    void removeRowsFromTable(List<Row> rowsToRemove)
    {
        var table = readSheet.getTables().get(0);
        for (Row r : rowsToRemove) {
            if (table.getEndCellReference().getRow() >= r.getRowNum() && r.getRowNum() > 1) {
                readSheet.shiftRows(r.getRowNum(),
                        table.getEndCellReference().getRow() + 1, -1);
            }
            readSheet.removeRow(r);
            CellReference newTableEnd = new CellReference(
                    table.getEndCellReference().getRow() - 1,
                    table.getEndColIndex());
            AreaReference newTableArea = new AreaReference(
                    table.getStartCellReference(),
                    newTableEnd,
                    SpreadsheetVersion.EXCEL2007
            );
            if (table.getRowCount() > 2) {
                table.setArea(newTableArea);
            }
        }
    }

    Row getRow(Integer index) {
        Row row = readSheet.getRow(rowIndex);
        if (row == null){
            row = readSheet.createRow(rowIndex);
        }
        return row;
    }

    void removeRow(List<Row> rowsToRemove) {
        log.info("Entered into removeRow method for removing " + rowsToRemove.size() + " rows from " + readSheet.getSheetName() + " sheet");
        int lastRowNum = readSheet.getLastRowNum();
        for (Row row : rowsToRemove){
            if (row.getRowNum() >= 0 && row.getRowNum() < lastRowNum) {
                readSheet.shiftRows(row.getRowNum(), lastRowNum + 1, -1);
            }
            readSheet.removeRow(row);
        }
    }


    abstract boolean isManagedColumn(Cell cell);

    abstract void updateUsingTemplate() throws IllegalAccessException;

    abstract void updateUsingLastUploadedFile() throws IllegalAccessException;

}
