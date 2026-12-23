package com.version1.pat.features;

public enum Feature {

    CUSTOMER_AUTH_CHECK("customer_auth_check");

    private String featureName;


    Feature(String featureName) {
        this.featureName = featureName;
    }

    public String getFeatureName() {
        return this.featureName;
    }
}
