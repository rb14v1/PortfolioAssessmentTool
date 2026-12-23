package com.version1.pat.customer.documents;

import java.util.Arrays;

public enum DocumentType {

    OFFLINE_TEMPLATE("customer-data"), AZURE_MIGRATE("azure-migrate"), MOVERE("movere-infrastructure"), MIGRATION("migration"), BUSINESS_CAPABILITY("business-capability"), AWS_MIGRATION_EVALUATOR("aws-migration-evaluator"), BESPOKE_DISCOVERY_DATA("bespoke-discovery-data"), SERVER_DEPENDENCY("server-dependency");

    private String type;

    DocumentType(String type) {
        this.type = type;
    }

    public String getType() {
        return this.type;
    }

    public static DocumentType ofType(String type) {
        return Arrays.stream(DocumentType.values()).filter(docType -> docType.getType().equals(type)).findFirst().get();
    }
}
