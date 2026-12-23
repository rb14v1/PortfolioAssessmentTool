package com.version1.pat.customer.portfolio.excel;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.Entity;
import com.version1.pat.customer.portfolio.application.Application;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.util.Set;

class AppSheetUpdater extends EntitySheetUpdater {

    public AppSheetUpdater(SXSSFWorkbook workbook, Customer customer) {
        super(workbook, customer, SheetType.APPLICATION);
    }

    @Override
    Set<? extends Entity> getEntities() {
        return customer.getApplications();
    }

    @Override
    Class<? extends Entity> getEntityClass() {
        return Application.class;
    }
}
