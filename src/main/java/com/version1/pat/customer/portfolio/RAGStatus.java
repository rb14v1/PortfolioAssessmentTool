package com.version1.pat.customer.portfolio;

import lombok.Getter;


@Getter
public enum RAGStatus {

    RED("Red"), AMBER("Amber"), GREEN("Green"), NONE("");

    private RAGStatus(String label) {
        this.label = label;
    }

    private String label;
}