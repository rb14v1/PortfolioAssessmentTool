package com.version1.pat.customer.portfolio.application;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.portfolio.Dto;
import com.version1.pat.customer.portfolio.Identifier;
import com.version1.pat.customer.portfolio.application.technology.Technology;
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
public class ApplicationDto extends Dto {

    private String alias;
    private String applicationGroup;
    @Derived
    private String associatedComponentCount;
    @Derived
    private String associatedDatabaseCount;
    @Derived
    private String associatedDependencyCount;
    @Derived
    private String associatedServerCount;
    @Derived
    private String associatedTotalStorage;
    @Count
    private String averageSupportCallsPerMonth;
    @ConfigValue("availability_sla")
    private String availabilitySLA;
    @ConfigValue("business_value")
    private String businessBenefit;
    @Derived
    @ConfigValue("business_value")
    private String businessBenefitDerived;
    @ConfigValue("business_criticality")
    private String businessCriticality;
    private String businessOwner;
    private String businessUnit;
    @ConfigValue("application_category")
    private String category;
    @Derived
    @ConfigValue("health_rag")
    private String healthRAGDerived;
    private String comments;
    @Derived
    @ConfigValue("application_complexity")
    private String complexityDerived;
    @Boolean
    private String customised;
    @ConfigValue("data_classification")
    private String dataClassification;
    private String devEstimate;
    private String description;
    @Boolean
    private String documentationAvailable;
    @Derived
    @ConfigValue("effort")
    private String effortDerived;
    @Date
    private String endOfLifeDate;
    @ConfigValue("environment")
    private String environment;
    @ConfigValue("hosting_location")
    private String hostingLocation;
    private String iam;
    private String impactedByProject;
    @Derived
    @ConfigValue("interfaces_count_rating")
    private String interfaceRankingDerived;
    @ConfigValue("investment_tier")
    private String investmentTier;
    private String isvName;
    private String licenseInformation;
    private String managedServiceProvider;
    @ConfigValue("migration_pattern")
    private String migrationPattern;
    @Derived
    private String migrationPatternDerived;
    private String migrationPatternReconciliationNotes;
    @Identifier(priority = 1)
    @ToString.Include
    private String name;
    @ConfigValue("priority")
    private String priority;
    @Boolean
    private String publicFacing;
    private String reasonOutOfScope;
    @ConfigValue("region")
    private String region;
    @ConfigValue("rpo")
    private String rpo;
    @ConfigValue("rto")
    private String rto;
    @ConfigValue("security_rating")
    private String securityRating;
    @ConfigValue("support_status")
    private String supportStatus;
    private String technicalOwner;
    @ConfigValue("application_type")
    private String type;
    private String userLocation;
    @Count
    private String userCount;
    @Derived
    @ConfigValue("no_of_users_rating")
    private String userRankingDerived;
    private String version;
    @Derived
    @ConfigValue("vm_count_rating")
    private String vmRankingDerived;
    @Derived
    private Set<Long> linkedInfrastructureIds;
    @Derived
    private Set<Long> linkedComponentIds;
    @Derived
    private Set<Long> linkedSubCapabilityIds;
    @Derived
    private Set<String> linkedSubCapNames;
    @Derived
    private Set<String> linkedBusinessCapNames;
    private Set<Technology> technologies;

    public void normaliseUnits(DocumentType documentType) {
        switch (documentType) {
            case OFFLINE_TEMPLATE:
            case AZURE_MIGRATE:
            case MOVERE:
            case BESPOKE_DISCOVERY_DATA:
            case AWS_MIGRATION_EVALUATOR:
                //nothing to do here as we don't yet map Application data from 3rd parties
                break;
            default:
                throw new ApiException("Unsupported document type");
        }
    }
}
