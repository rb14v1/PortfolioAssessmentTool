package com.version1.pat.customer.portfolio.dependency;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.portfolio.Entity;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.util.ExcelColumn;
import com.version1.pat.customer.portfolio.entitycompleteness.RequiredForCompleteness;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.*;

@javax.persistence.Entity
@Table(name = "dependencies")
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
public class Dependency extends Entity {

    @ExcelColumn(name = "Comments")
    @Column(name = "comments")
    private String comments;

    @ExcelColumn(name = "Dependency Technology")
    @Column(name = "dependency_technology")
    @RequiredForCompleteness
    private String dependencyTechnology;

    @ExcelColumn(name = "Dependency Type")
    @Column(name = "dependency_type")
    @RequiredForCompleteness
    private String dependencyType;

    @ExcelColumn(name = "Dependent On")
    @Column(name = "dependent_on")
    @RequiredForCompleteness
    private String dependentOn;

    @ExcelColumn(name = "Direction")
    @Column(name = "direction")
    @RequiredForCompleteness
    private String direction;

    @ExcelColumn(name = "Frequency")
    @Column(name = "frequency")
    @RequiredForCompleteness
    private String frequency;

    @ExcelColumn(name = "Via")
    @Column(name = "via")
    private String via;

    @ExcelColumn(name = "Volume")
    @Column(name = "volume")
    @RequiredForCompleteness
    private String volume;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST,CascadeType.REFRESH})
    @JoinColumn(name = "application_id")
    @JsonIgnore
    private Application application;

    public EntityType getEntityType() {
        return EntityType.DEPENDENCY;
    }

    public String getEntityReference() {
        return "";
    }

    @PreRemove
    public void removeDependency() {
        if (this.application != null) {
            this.setApplication(null);
        }
        this.setCustomer(null);
    }

}
