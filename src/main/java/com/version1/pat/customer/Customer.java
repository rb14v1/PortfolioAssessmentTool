package com.version1.pat.customer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.businesscapability.BusinessCapability;
import com.version1.pat.customer.config.CustomerConfig;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.datacentre.DataCentre;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import java.util.Comparator;
import java.util.Date;
import java.util.Optional;
import java.util.Set;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import com.version1.pat.customer.user.CustomerUser;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "customers")
@Getter
@Setter
public class Customer {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(columnDefinition = "text")
  private String customerName;

  @Column
  private String status;

  @Column(columnDefinition = "text")
  private String comment;

  @Column(columnDefinition = "text")
  private String targetCloud;

  @Embedded
  private AuditInfo auditInfo;

  @Column(columnDefinition = "text")
  private String carbonEmissions;

  @Column
  private Date serverDependencyDataCollectionStart;

  @Column
  private Date serverDependencyDataCollectionEnd;

  @JsonIgnore
  @OneToMany(mappedBy = "customer", orphanRemoval = true)
  private Set<Application> applications;

  @JsonIgnore
  @OneToMany(mappedBy = "customer", orphanRemoval = true)
  private Set<Dependency> dependencies;

  @JsonIgnore
  @OneToMany(mappedBy = "customer", orphanRemoval = true)
  private Set<Component> components;

  @JsonIgnore
  @OneToMany(mappedBy = "customer", orphanRemoval = true)
  private Set<Infrastructure> infrastructures;

  @JsonIgnore
  @OneToMany(mappedBy = "customer", orphanRemoval = true)
  private Set<CustomerConfig> CustomerConfigs;

  @JsonIgnore
  @OneToMany(mappedBy = "customer", orphanRemoval = true)
  private Set<Document> documents;

  @JsonIgnore
  @OneToMany(mappedBy = "customer", orphanRemoval = true)
  private Set<DataCentre> dataCenters;

  @JsonIgnore
  @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL)
  private Set<Project> projects;

  @JsonIgnore
  @OneToMany(mappedBy = "customer", orphanRemoval = true)
  private Set<BusinessCapability> businessCapabilities;

  @JsonIgnore
  @OneToMany(mappedBy = "customer", orphanRemoval = true)
  private Set<CustomerUser> customerUsers;

  @JsonIgnore
  @Transient
  public Optional<Document> getLastUploadedOfflinePortfolioDoc() {
    return getDocuments().stream().filter(
        document -> document.getDocumentType().equals(DocumentType.OFFLINE_TEMPLATE.getType())).max(
        Comparator.comparing(document -> document.getAuditInfo().getCreatedDate()));
  }
}
