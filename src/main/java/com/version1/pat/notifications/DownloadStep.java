package com.version1.pat.notifications;

import lombok.Getter;

@Getter
public enum DownloadStep {

    STEP_1_WORKBOOK_LOADED(1, "Workbook loaded"),
    STEP_2_APPS_LOADED(2, "Application sheet updated"),
    STEP_3_INFRA_LOADED(3, "Infrastructure sheet updated"),
    STEP_4_COMPS_LOADED(4, "Component sheet updated"),
    STEP_5_DEPS_LOADED(5, "Dependency sheet updated"),
    STEP_6_AI_LOADED(6, "Application-Infrastructure sheet updated"),
    STEP_7_AC_LOADED(7, "Application-Components sheet updated"),
    STEP_8_AD_LOADED(8, "Application-Dependency sheet updated"),
    STEP_9_IC_LOADED(9, "Infrastructure-Components sheet updated"),

    STEP_10_DC_LOADED(10, "DataCentres sheet updated"),

    STEP_11_TECH_LOADED(11, "Technologies sheet updated");

    private int step;
    private String message;

    DownloadStep(int step, String message) {
        this.step = step;
        this.message = message;
    }
}
