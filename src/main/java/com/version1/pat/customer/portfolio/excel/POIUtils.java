package com.version1.pat.customer.portfolio.excel;

import java.math.BigDecimal;
import java.util.Date;

import com.version1.pat.util.DateUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;

public class POIUtils {

    public static void setCellValue(Row row, Integer columnPosition, Object valueOfCell) {
        if (valueOfCell != null && row != null && columnPosition != null) {
            Cell cell = row.createCell(columnPosition);
            if (valueOfCell instanceof Integer) {
                cell.setCellValue((Integer) valueOfCell);
            } else if (valueOfCell instanceof Long) {
                cell.setCellValue((Long) valueOfCell);
            } else if (valueOfCell instanceof Short) {
                cell.setCellValue((Short) valueOfCell);
            } else if (valueOfCell instanceof Float) {
                cell.setCellValue((Float) valueOfCell);
            } else if (valueOfCell instanceof BigDecimal) {
                cell.setCellValue(valueOfCell.toString());
            } else if (valueOfCell instanceof Date) {
                cell.setCellValue(DateUtils.dateToString((Date) valueOfCell));
            } else if (valueOfCell instanceof String) {
                cell.setCellValue((String) valueOfCell);
            } else if (valueOfCell instanceof Boolean) {
                String value = valueOfCell != null ? ((Boolean) valueOfCell).booleanValue() ? "Yes" : "No" : "";
                cell.setCellValue(value);
            } else {
                cell.setCellValue("");
            }
        }
    }
}
