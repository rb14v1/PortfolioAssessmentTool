package com.version1.pat.customer.portfolio.excel;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.util.List;

class InfraCompSheetUpdater extends LinkSheetUpdater {

    InfraCompSheetUpdater(SXSSFWorkbook workbook, Customer customer, List<? extends LinkRecord> records) {
        super(workbook, customer, records, SheetType.INFRASTRUCTURE_COMPONENTS);
    }

    String[] getHeaderNames() {
        return new String[]{"Infrastructure Id", "Infrastructure Name", "Component Id", "Component Name", "Description"};
    }

    @Override
    Integer getLinkedFromIdPos() {
        return this.headers.get("Infrastructure Id");
    }

    @Override
    Integer getLinkedFromNamePos() {
        return this.headers.get("Infrastructure Name");
    }

    @Override
    Integer getLinkedToIdPos() {
        return this.headers.get("Component Id");
    }

    @Override
    Integer getLinkedToNamePos() {
        return this.headers.get("Component Name");
    }

}
