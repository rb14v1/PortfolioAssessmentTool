package com.version1.pat.customer.portfolio.excel;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.NumberToTextConverter;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
abstract class LinkSheetUpdater extends SheetUpdater {

    private List<? extends LinkRecord> records;

    public LinkSheetUpdater(SXSSFWorkbook workbook, Customer customer, List<? extends LinkRecord> records, SheetType sheetType) {
        super(workbook, customer,sheetType);
        this.records = records;

        this.mapHeaderColumnPositions();

        if (CollectionUtils.isEmpty(headers)) {
            log.error("Unable to read sheet headers on sheet " + sheetType + " for customer " + customer.getId());
        }
    }

    void updateUsingTemplate() {
        for (var record : records) {
            writeRow(record.getLinkedFromId(), getLinkedFromIdPos(), record.getLinkedFromName(), getLinkedFromNamePos(), record.getLinkedToId(), getLinkedFromIdPos(), record.getLinkedToName(), getLinkedFromNamePos());
            rowIndex++;
        }
    }

    void updateUsingLastUploadedFile() {
        Set<String> matchedRecords = new HashSet<>();
        List<Row> rowsToRemove = new ArrayList<>();
        for (Row row : readSheet) {
            if (row.getRowNum() == HEADER_ROW_POSITION)
                continue;

            if (row.getCell(getLinkedFromIdPos()) == null) {
                break;
            }

            Long linkFromId = Long.valueOf(NumberToTextConverter.toText(row.getCell(getLinkedFromIdPos()).getNumericCellValue()));
            Long linkToId = Long.valueOf(NumberToTextConverter.toText(row.getCell(getLinkedToIdPos()).getNumericCellValue()));

            Optional<? extends LinkRecord> matchingRecordOnDB = records.stream().filter(record -> record.getLinkedFromId().equals(linkFromId) && record.getLinkedToId().equals(linkToId)).findFirst();
            if (matchingRecordOnDB.isEmpty()) {
                rowsToRemove.add(row);
                rowIndex++;
                continue;
            }

            POIUtils.setCellValue(row, getLinkedFromNamePos(), matchingRecordOnDB.get().getLinkedFromName());
            POIUtils.setCellValue(row, getLinkedToNamePos(), matchingRecordOnDB.get().getLinkedToName());
            matchedRecords.add(matchingRecordOnDB.get().getId());

            rowIndex++;
        }

        log.info("Matched " + matchedRecords.size() + " records on sheet.");
        
        log.info("Removing " + rowsToRemove.size() + " rows from sheet " + sheetType);
        rowsToRemove.stream().forEach(row -> readSheet.removeRow(row));
        rowIndex -= rowsToRemove.size();

        Set<LinkRecord> unmatchedRecords =
            records.stream().filter(record -> matchedRecords.contains(record.getId()) == false).collect(Collectors.toSet());

        if (unmatchedRecords.size() > 0)
            for (var record : unmatchedRecords) {
                log.info("Adding new record " + record.getLinkedFromId() + ":" + record.getLinkedToId() + " to sheet " + sheetType + " at index " + rowIndex);
                writeRow(record.getLinkedFromId(), getLinkedFromIdPos(), record.getLinkedFromName(), getLinkedFromNamePos(), record.getLinkedToId(), getLinkedToIdPos(), record.getLinkedToName(), getLinkedToNamePos());
                rowIndex++;
            }
    }

    private void writeRow(Long linkFromId, Integer linkFromIdPos, String linkFromName, Integer linkFromNamePos, Long linkToId, Integer linkToIdPos, String linkToName, Integer linkToNamePos) {
        Row row = readSheet.getRow(rowIndex);
        if (row == null){
            row = readSheet.createRow(rowIndex);
        }
        if(linkFromId == null && linkToId == null) {
            removeRow(Arrays.asList(row));
        }
        POIUtils.setCellValue(row, linkFromIdPos, linkFromId);
        POIUtils.setCellValue(row, linkFromNamePos, linkFromName);
        POIUtils.setCellValue(row, linkToIdPos, linkToId);
        POIUtils.setCellValue(row, linkToNamePos, linkToName);
    }

    boolean isManagedColumn(Cell cell) {
        return Arrays.stream(getHeaderNames()).anyMatch(header -> header.equals(cell.getStringCellValue()));
    }

    abstract Integer getLinkedFromIdPos();
    abstract Integer getLinkedFromNamePos();
    abstract Integer getLinkedToIdPos();
    abstract Integer getLinkedToNamePos();
    abstract String[] getHeaderNames();
}
