package com.version1.pat.customer.portfolio.component;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.portfolio.Dto;
import com.version1.pat.customer.portfolio.Identifier;
import com.version1.pat.lookups.products.ProductCategory;
import com.version1.pat.validation.annotations.Boolean;
import com.version1.pat.validation.annotations.*;
import lombok.*;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
@ProductField(category = ProductCategory.DB, name = "componentTechnology", version = "version")
public class ComponentDto extends Dto {

    @Derived
    @ConfigValue("health_rag")
    private String healthRAGDerived;
    @Boolean
    private String clustered;
    private String comments;
    @Identifier(priority = 1)
    @ToString.Include
    private String componentName;
    private String componentOptionUsed;
    @ConfigValue("database_engine")
    private String componentTechnology;
    @ConfigValue("component_type")
    private String componentType;
    private String databaseInstanceName;
    private String databaseName;
    @Gigabyte
    private String databaseSize;
    private String description;
    @Date
    private String endOfSupportDate;
    private String environment;
    private String isvName;
    @ConfigValue("migration_pattern")
    private String migrationPattern;
    private String migrationPatternReconciliationNotes;
    private String serviceOwner;
    private String supportContact;
    @Derived
    private String supportStatusDerived;
    private String version;
    @Derived
    private Set<Long> linkedApplicationIds;
    @Derived
    private Set<Long> linkedInfrastructureIds;

    public void normaliseUnits(DocumentType documentType) {
        switch (documentType) {
            case OFFLINE_TEMPLATE:
            case AZURE_MIGRATE:
            case MOVERE:
            case BESPOKE_DISCOVERY_DATA:
            case AWS_MIGRATION_EVALUATOR:
                //nothing to do here as we don't yet map Component data from 3rd parties
                break;
            default:
                throw new ApiException("Unsupported document type");
        }
    }
}
