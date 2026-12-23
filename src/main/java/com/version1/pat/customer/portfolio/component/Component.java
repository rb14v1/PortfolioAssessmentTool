package com.version1.pat.customer.portfolio.component;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Set;

import static com.version1.pat.util.DateUtils.DATE_FORMAT;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.Entity;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.util.ExcelColumn;
import com.version1.pat.customer.portfolio.entitycompleteness.RequiredForCompleteness;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@javax.persistence.Entity
@Table(name = "components")
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
public class Component extends Entity {

    @ExcelColumn(name = "Technical Debt (Derived)")
    @Column(name = "health_rag_derived")
    private String healthRAGDerived;

    @ExcelColumn(name = "Clustered?")
    @Column(name = "clustered")
    private Boolean clustered;

    @ExcelColumn(name = "Comments")
    @Column(name = "comments")
    private String comments;

    @ExcelColumn(name = "Component Name")
    @Column(name = "component_name")
    @RequiredForCompleteness
    private String componentName;

    @ExcelColumn(name = "Component Options Used")
    @Column(name = "component_option_used")
    private String componentOptionUsed;

    @ExcelColumn(name = "Component Technology")
    @Column(name = "component_technology")
    @RequiredForCompleteness
    private String componentTechnology;

    @ExcelColumn(name = "Component Type")
    @Column(name = "component_type")
    @RequiredForCompleteness
    private String componentType;

    @ExcelColumn(name = "Database Instance Name")
    @Column(name = "database_instance_name")
    private String databaseInstanceName;

    @ExcelColumn(name = "Database Name")
    @Column(name = "database_name")
    private String databaseName;

    @ExcelColumn(name = "Database Size (GB)")
    @Column(name = "database_size_gb")
    private BigDecimal databaseSize;

    @ExcelColumn(name = "Description")
    @Column(name = "description")
    private String description;

    @ExcelColumn(name = "End Of Support Date (dd/mm/yyyy)")
    @Column(name = "end_of_support_date")
    @JsonFormat(pattern = DATE_FORMAT)
    @RequiredForCompleteness
    private Date endOfSupportDate;

    @ExcelColumn(name = "Environment")
    @Column(name = "environment")
    @RequiredForCompleteness
    private String environment;

    @ExcelColumn(name = "ISV Name")
    @Column(name = "isv_name")
    @RequiredForCompleteness
    private String isvName;

    @ExcelColumn(name = "Migration Pattern")
    @Column(name = "migration_pattern")
    private String migrationPattern;

    @ExcelColumn(name = "System Recommended Migration Pattern")
    @Column(name = "migration_pattern_derived")
    private String migrationPatternDerived;

    @ExcelColumn(name = "Migration Pattern Reconciliation Notes")
    @Column(name = "migration_pattern_reconciliation_notes")
    private String migrationPatternReconciliationNotes;

    @ExcelColumn(name = "Service Owner")
    @Column(name = "service_owner")
    @RequiredForCompleteness
    private String serviceOwner;

    @ExcelColumn(name = "Support Contact")
    @Column(name = "support_contact")
    private String supportContact;

    @ExcelColumn(name = "Support Status (Derived)")
    @Column(name = "support_status_derived")
    private String supportStatusDerived;

    @ExcelColumn(name = "Version")
    @Column(name = "version")
    @RequiredForCompleteness
    private String version;

    @JsonIgnore
    @OneToMany(mappedBy = "component", cascade = CascadeType.ALL)
    private Set<AppComp> applications;

    @OneToMany(mappedBy = "component", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<InfraComp> infrastructures;

    public EntityType getEntityType() {
        return EntityType.COMPONENT;
    }

    public String getEntityReference() {
        return this.componentName;
    }

    @PreRemove
    public void removeComponent() {
        if (this.applications != null) {
            this.applications.clear();
        }
        if (this.infrastructures != null) {
            this.infrastructures.clear();
        }
        this.setCustomer(null);
    }

}