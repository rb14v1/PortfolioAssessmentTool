package com.version1.pat.customer.portfolio.excel;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.util.List;

class AppDepSheetUpdater extends LinkSheetUpdater {

    AppDepSheetUpdater(SXSSFWorkbook workbook, Customer customer, List<? extends LinkRecord> records) {
        super(workbook, customer, records, SheetType.APPLICATION_DEPENDENCIES);
    }

    String[] getHeaderNames() {
        return new String[]{"Application Id", "Application Name", "Dependency Id", "Dependency Name", "Description"};
    }

    @Override
    Integer getLinkedFromIdPos() {
        return this.headers.get("Application Id");
    }

    @Override
    Integer getLinkedFromNamePos() {
        return this.headers.get("Application Name");
    }

    @Override
    Integer getLinkedToIdPos() {
        return this.headers.get("Dependency Id");
    }

    @Override
    Integer getLinkedToNamePos() {
        return this.headers.get("Dependency Name");
    }

}
