package com.version1.pat.customer.portfolio.excel;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.Entity;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.util.Set;

class InfraSheetUpdater extends EntitySheetUpdater {

    public InfraSheetUpdater(SXSSFWorkbook workbook, Customer customer) {
        super(workbook, customer, SheetType.INFRASTRUCTURE);
    }

    @Override
    Set<? extends Entity> getEntities() {
        return customer.getInfrastructures();
    }

    @Override
    Class<? extends Entity> getEntityClass() {
        return Infrastructure.class;
    }
}
