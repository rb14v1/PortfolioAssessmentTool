package com.version1.pat.customer.portfolio.rules;

public enum MigrationPatternType {

    REHOST("Rehost"),
    REPLATFORM("Replatform"),
    UNKNOWN("Unknown");

    private String type;

    MigrationPatternType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
