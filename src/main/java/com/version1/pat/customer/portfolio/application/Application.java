package com.version1.pat.customer.portfolio.application;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;

import static com.version1.pat.util.DateUtils.DATE_FORMAT;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.businesscapability.SubCapabilityApp;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.Entity;
import com.version1.pat.customer.portfolio.application.technology.Technology;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.util.ExcelColumn;
import com.version1.pat.customer.portfolio.entitycompleteness.RequiredForCompleteness;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@javax.persistence.Entity
@Table(name = "applications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
@ToString(onlyExplicitlyIncluded = true)
public class Application extends Entity {

    @ExcelColumn(name = "Application Alias")
    @Column(name = "alias")
    private String alias;

    @ExcelColumn(name = "Average Support Calls Per Month")
    @Column(name = "average_support_calls_per_month")
    private Integer averageSupportCallsPerMonth;

    @ExcelColumn(name = "Business Criticality")
    @Column(name = "business_criticality")
    @RequiredForCompleteness
    private String businessCriticality;

    @ExcelColumn(name = "Business Owner")
    @Column(name = "business_owner")
    @RequiredForCompleteness
    private String businessOwner;

    @ExcelColumn(name = "Business Unit")
    @Column(name = "business_unit")
    private String businessUnit;

    @ExcelColumn(name = "Category")
    @Column(name = "category")
    private String category;

    @ExcelColumn(name = "Technical Debt (Derived)")
    @Column(name = "health_rag_derived")
    private String healthRAGDerived;

    @ExcelColumn(name = "Comments / Notes")
    @Column(name = "comments")
    private String comments;

    @ExcelColumn(name = "Customised?")
    @Column(name = "customised")
    private Boolean customised;

    @ExcelColumn(name = "Data Classification")
    @Column(name = "data_classification")
    @RequiredForCompleteness
    private String dataClassification;

    @ExcelColumn(name = "Dev Estimate")
    @Column(name = "dev_estimate")
    private String devEstimate;

    @ExcelColumn(name = "Application Description")
    @Column(name = "description")
    private String description;

    @ExcelColumn(name = "Documentation Available?")
    @Column(name = "documentation_available")
    private Boolean documentationAvailable;

    @ExcelColumn(name = "End of Life Date (dd/mm/yyyy)")
    @Column(name = "end_of_life_date")
    @JsonFormat(pattern = DATE_FORMAT)
    private Date endOfLifeDate;

    @ExcelColumn(name = "Environment")
    @Column(name = "environment")
    @RequiredForCompleteness
    private String environment;

    @ExcelColumn(name = "Application Group")
    @Column(name = "application_group")
    @RequiredForCompleteness
    private String applicationGroup;

    @ExcelColumn(name = "Hosting Location")
    @Column(name = "hosting_location")
    private String hostingLocation;

    @ExcelColumn(name = "Method of IAM")
    @Column(name = "iam")
    private String iam;

    @ExcelColumn(name = "Impacted by Project")
    @Column(name = "impacted_by_project")
    private String impactedByProject;

    @ExcelColumn(name = "Investment Tier")
    @Column(name = "investment_tier")
    private String investmentTier;

    @ExcelColumn(name = "ISV Name")
    @Column(name = "isv_name")
    private String isvName;

    @ExcelColumn(name = "License Information")
    @Column(name = "license_information")
    private String licenseInformation;

    @ExcelColumn(name = "Managed Service Provider")
    @Column(name = "managed_service_provider")
    private String managedServiceProvider;

    @ExcelColumn(name = "Migration Pattern")
    @Column(name = "migration_pattern")
    private String migrationPattern;

    @ExcelColumn(name = "System Recommended Migration Pattern")
    @Column(name = "migration_pattern_derived")
    private String migrationPatternDerived;

    @ExcelColumn(name = "Migration Pattern Reconciliation Notes")
    @Column(name = "migration_pattern_reconciliation_notes")
    private String migrationPatternReconciliationNotes;

    @ExcelColumn(name = "Application Name")
    @Column(name = "name")
    @ToString.Include
    @RequiredForCompleteness
    private String name;

    @ExcelColumn(name = "Priority")
    @Column(name = "priority")
    private String priority;

    @ExcelColumn(name = "Public Facing?")
    @Column(name = "public_facing")
    @RequiredForCompleteness
    private Boolean publicFacing;

    @ExcelColumn(name = "Reasons Out Of Scope")
    @Column(name = "reason_out_of_scope")
    private String reasonOutOfScope;

    @ExcelColumn(name = "Region")
    @Column(name = "region")
    private String region;

    @ExcelColumn(name = "Security Rating")
    @Column(name = "security_rating")
    private String securityRating;

    @ExcelColumn(name = "Support Status")
    @Column(name = "support_status")
    @RequiredForCompleteness
    private String supportStatus;

    @ExcelColumn(name = "Technical Owner")
    @Column(name = "technical_owner")
    @RequiredForCompleteness
    private String technicalOwner;

    @ExcelColumn(name = "Application Type")
    @Column(name = "type")
    @RequiredForCompleteness
    private String type;

    @ExcelColumn(name = "User Locations")
    @Column(name = "user_location")
    private String userLocation;

    @ExcelColumn(name = "User Count")
    @Column(name = "user_count")
    private Integer userCount;

    @ExcelColumn(name = "Application Version")
    @Column(name = "version")
    private String version;

    @ExcelColumn(name = "Business Benefit")
    @Column(name = "business_benefit")
    private String businessBenefit;

    @ExcelColumn(name = "Business Benefit (Derived)")
    @Column(name = "business_benefit_derived")
    private String businessBenefitDerived;

    @ExcelColumn(name = "RPO")
    @Column(name = "rpo")
    private String rpo;

    @ExcelColumn(name = "RTO")
    @Column(name = "rto")
    private String rto;

    @ExcelColumn(name = "Availability SLA")
    @Column(name = "availability_sla")
    private String availabilitySLA;

    @ExcelColumn(name = "Complexity (Derived)")
    @Column(name = "complexity_derived")
    private String complexityDerived;

    @ExcelColumn(name = "Effort (Derived)")
    @Column(name = "effort_derived")
    private String effortDerived;

    @ExcelColumn(name = "Interface Ranking (Derived)")
    @Column(name = "interface_ranking_derived")
    private String interfaceRankingDerived;

    @ExcelColumn(name = "User Ranking (Derived)")
    @Column(name = "user_ranking_derived")
    private String userRankingDerived;

    @Column(name = "vm_ranking_derived")
    private String vmRankingDerived;

    @JsonIgnore
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL)
    private Set<AppComp> components;

    @JsonIgnore
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL)
    private Set<AppInfra> infrastructures;

    @JsonIgnore
    @OneToMany(mappedBy = "application", cascade = {CascadeType.PERSIST,CascadeType.REFRESH})
    private Set<Dependency> dependencies;

    @JsonIgnore
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL)
    private Set<SubCapabilityApp> subCapabilities;

    @JsonIgnore
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL)
    private Set<Technology> technologies;

    public EntityType getEntityType() {
        return EntityType.APPLICATION;
    }

    public String getEntityReference() {
        return this.name;
    }

    @ExcelColumn(name="Associated Component Count (Derived)")
    @Transient
    public Integer getAssociatedComponentCount() {
        return components != null ? components.size() : 0;
    }

    @ExcelColumn(name="Associated Db Count (Derived)")
    @Transient
    public Integer getAssociatedDatabaseCount() {
        return components != null ?
                components.stream().filter(component -> {return component.getComponent().getComponentType() != null && component.getComponent().getComponentType().equals("Database");}).collect(Collectors.toList()).size()
                : 0;
    }

    @ExcelColumn(name="Associated Dependency Count (Derived)")
    @Transient
    public Integer getAssociatedDependencyCount() {
        return dependencies != null ? dependencies.size() : 0;
    }

    @ExcelColumn(name="Associated Server or VM Count (Derived)")
    @Transient
    public Integer getAssociatedServerCount() {
        return infrastructures != null ? infrastructures.size() : 0;
    }

    @ExcelColumn(name = "Associated Total Storage Size (GB) (Derived)")
    @Transient
    public BigDecimal getAssociatedTotalStorage() {
        return infrastructures != null ? BigDecimal.valueOf(infrastructures.stream().filter(infrastructure -> infrastructure.getInfrastructure().getStorage() != null).mapToDouble(infra -> {return infra.getInfrastructure().getStorage().doubleValue();}).sum())
                : BigDecimal.ZERO;
    }

    @PreRemove
    public void removeApplication(){
        if (this.infrastructures != null) {
            this.infrastructures.remove(this);
            this.infrastructures.clear();
        } if (this.components != null) {
            this.components.remove(this);
            this.components.clear();
        } if (this.dependencies != null) {
            this.dependencies.forEach(dependency -> {
                dependency.setApplication(null);
            });
            this.dependencies.clear();
        } if (this.subCapabilities != null) {
            this.subCapabilities.clear();
        } if (this.technologies != null) {
            this.technologies.clear();
        }
        this.setCustomer(null);
    }

}
