package com.version1.pat.customer.portfolio.excel;

public enum SheetType {

    APPLICATION("Applications"),
    INFRASTRUCTURE("Infrastructures"),
    DEPENDENCY("Dependencies"),
    COMPONENT("Components"),
    DATACENTRE("DataCentres"),
    TECHNOLOGY("Technologies"),
    APPLICATION_INFRASTRUCTURES("Application-Infrastructures"),
    APPLICATION_DEPENDENCIES("Application-Dependencies"),
    APPLICATION_COMPONENTS("Application-Components"),
    INFRASTRUCTURE_COMPONENTS("Infrastructure-Components"),

    LOOKUPS("Lookups"),

    RECORDS("Records");

    private String sheetName;

    SheetType(String sheetName) {
        this.sheetName = sheetName;
    }

    public String getSheetName() {
        return sheetName;
    }
}
