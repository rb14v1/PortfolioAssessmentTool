package com.version1.pat.customer.portfolio.excel;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.Entity;
import com.version1.pat.customer.portfolio.component.Component;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.util.Set;

class ComponentSheetUpdater extends EntitySheetUpdater {

    public ComponentSheetUpdater(SXSSFWorkbook workbook, Customer customer) {
        super(workbook, customer, SheetType.COMPONENT);
    }

    @Override
    Set<? extends Entity> getEntities() {
        return customer.getComponents();
    }

    @Override
    Class<? extends Entity> getEntityClass() {
        return Component.class;
    }
}
