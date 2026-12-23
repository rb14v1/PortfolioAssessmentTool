package com.version1.pat.customer.portfolio.excel;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.Entity;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.util.Set;

class DependencySheetUpdater extends EntitySheetUpdater {

    public DependencySheetUpdater(SXSSFWorkbook workbook, Customer customer) {
        super(workbook, customer, SheetType.DEPENDENCY);
    }

    @Override
    Set<? extends Entity> getEntities() {
        return customer.getDependencies();
    }

    @Override
    Class<? extends Entity> getEntityClass() {
        return Dependency.class;
    }
}
