package com.version1.pat.customer.portfolio.infrastructure;

import lombok.Getter;

@Getter
public enum ProductSupportStatus {

    MAINSTREAM("Mainstream"), EXTENDED("Extended"), OUT_OF_SUPPORT("Out Of Support"), NONE("");

    private ProductSupportStatus(String label) {
        this.label = label;
    }

    private String label;
}
