package com.version1.pat.customer.portfolio.infrastructure;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import static com.version1.pat.util.DateUtils.DATE_FORMAT;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.datacentre.DataCentre;
import com.version1.pat.customer.portfolio.Entity;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.util.ExcelColumn;
import com.version1.pat.customer.portfolio.entitycompleteness.RequiredForCompleteness;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.util.StringUtils;

@javax.persistence.Entity
@Table(name = "infrastructures")
@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
public class Infrastructure extends Entity {

    @ExcelColumn(name = "Actual Memory Utilisation (%)")
    @Column(name = "actual_memory_utilization")
    private String actualMemoryUtilization;

    @ExcelColumn(name = "Actual Processor Utilisation (%)")
    @Column(name = "actual_processor_utilization")
    private String actualProcessorUtilization;

    @ExcelColumn(name = "Actual Storage Utilisation (%)")
    @Column(name = "actual_storage_utilization")
    private String actualStorageUtilization;

    @ExcelColumn(name = "Technical Debt (Derived)")
    @Column(name = "health_rag_derived")
    private String healthRAGDerived;

    @ExcelColumn(name = "Azure Cloud Readiness")
    @Column(name = "cloud_readiness")
    private String cloudReadiness;

    @ExcelColumn(name = "Azure Cloud Readiness Issues")
    @Column(name = "cloud_readiness_issues")
    private String cloudReadinessIssues;

    @ExcelColumn(name = "Comments / Notes")
    @Column(name = "comments")
    private String comments;

    @ExcelColumn(name = "vCPU / CPU / Cores")
    @Column(name = "cores")
    private Short cores;

    @ExcelColumn(name = "Description")
    @Column(name = "description")
    private String description;

    @ExcelColumn(name = "OS End of Support Date (Derived)")
    @Column(name = "end_of_support_date")
    @JsonFormat(pattern = DATE_FORMAT)
    private Date endOfSupportDate;

    @ExcelColumn(name = "Environment")
    @Column(name = "environment")
    @RequiredForCompleteness
    private String environment;

    @ExcelColumn(name = "Hosting Location")
    @Column(name = "hosting_location")
    private String hostingLocation;

    @ExcelColumn(name = "Hypervisor")
    @Column(name = "hypervisor")
    private String hypervisor;

    @ExcelColumn(name = "Infrastructure Type")
    @Column(name = "infrastructure_type")
    private String infrastructureType;

    @ExcelColumn(name = "IP Address")
    @Column(name = "ip_addresses")
    private String ipAddresses;

    @ExcelColumn(name = "MAC Address")
    @Column(name = "mac_address")
    private String macAddress;

    @ExcelColumn(name = "Machine Type")
    @Column(name = "machine_type")
    private String machineType;

    @ExcelColumn(name = "Migration Pattern")
    @Column(name = "migration_pattern")
    private String migrationPattern;

    @ExcelColumn(name = "System Recommended Migration Pattern")
    @Column(name = "migration_pattern_derived")
    private String migrationPatternDerived;

    @ExcelColumn(name = "Migration Pattern Reconciliation Notes")
    @Column(name = "migration_pattern_reconciliation_notes")
    private String migrationPatternReconciliationNotes;

    @ExcelColumn(name = "Predicted Monthly Compute Cost (EUR)")
    @Column(name = "monthly_compute_cost")
    private String monthlyComputeCost;

    @ExcelColumn(name = "Predicted Monthly Storage Cost (EUR)")
    @Column(name = "monthly_storage_cost")
    private String monthlyStorageCost;

    @ExcelColumn(name = "Server/VM/Appliance Name")
    @Column(name = "name")
    @RequiredForCompleteness
    private String name;

    @ExcelColumn(name = "NIC Count")
    @Column(name = "nic_count")
    private Short nicCount;

    @ExcelColumn(name = "Operating System")
    @Column(name = "operating_system")
    @RequiredForCompleteness
    private String operatingSystem;

    @ExcelColumn(name = "Operating System Version")
    @Column(name = "operating_system_version")
    private String operatingSystemVersion;

    @ExcelColumn(name = "RAM (MB)")
    @Column(name = "ram")
    private Integer ram;

    @ExcelColumn(name = "Reason Out of Scope")
    @Column(name = "reason_out_of_scope")
    private String reasonOutOfScope;

    @ExcelColumn(name = "Server Owner")
    @Column(name = "server_owner")
    private String serverOwner;

    @ExcelColumn(name = "Server Type")
    @Column(name = "server_type")
    @RequiredForCompleteness
    private String serverType;

    @ExcelColumn(name = "Storage (GB)")
    @Column(name = "storage_gb")
    private BigDecimal storage;

    @ExcelColumn(name = "Support Group or Owner")
    @Column(name = "support_group")
    private String supportGroup;

    @ExcelColumn(name = "OS Support Status (Derived)")
    @Column(name = "support_status")
    private String supportStatus;

    @ExcelColumn(name = "Technical Owner")
    @Column(name = "technical_owner")
    private String technicalOwner;

    @ExcelColumn(name = "Recommended Tier 1 Storage")
    @Column(name = "tier1_storage_count")
    private Short tier1StorageCount;

    @ExcelColumn(name = "Recommended Tier 2 Storage")
    @Column(name = "tier2_storage_count")
    private Short tier2StorageCount;

    @ExcelColumn(name = "Recommended Tier 3 Storage")
    @Column(name = "tier3_storage_count")
    private Short tier3StorageCount;

    @ExcelColumn(name = "Recommended Tier 4 Storage")
    @Column(name = "tier4_storage_count")
    private Short tier4StorageCount;

    @ExcelColumn(name = "Used RAM (MB)")
    @Column(name = "used_ram")
    private Integer usedRam;

    @ExcelColumn(name = "Used Storage (GB)")
    @Column(name = "used_storage_gb")
    private BigDecimal usedStorage;

    @ExcelColumn(name = "VM Host")
    @Column(name = "vm_host")
    private String vmHost;

    @ExcelColumn(name="Processor")
    @Column(name = "processor")
    private String processor;

    @ExcelColumn(name="Threads")
    @Column(name = "threads")
    private Short threads;

    @ExcelColumn(name="Sockets")
    @Column(name = "sockets")
    private Integer sockets;

    @ExcelColumn(name="HDD Count")
    @Column(name = "hdd_count")
    private Short hddCount;

    @ExcelColumn(name="SSD Count")
    @Column(name = "ssd_count")
    private Short ssdCount;

    @ExcelColumn(name="Vm Up Time (hrs)")
    @Column(name = "running_time_hrs_per_day")
    private Integer runningTimeHrsPerDay;

    @ExcelColumn(name = "Recommended Size")
    @Column(name = "recommended_size")
    private String recommendedSize;

    @ExcelColumn(name="Recommended Provider")
    @Column(name = "recommended_provider")
    private String recommendedProvider;

    @ExcelColumn(name="Recommended Region")
    @Column(name = "recommended_region")
    private String recommendedRegion;

    @ExcelColumn(name = "Recommended Up Time")
    @Column(name = "recommended_up_time")
    private Integer recommendedUpTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "data_centre_id")
    @JsonIgnore
    @ToString.Exclude
    private DataCentre dataCentre;

    @ExcelColumn(name="Data Centre Id")
    public Long getDataCentreId() {
        return dataCentre!=null ? dataCentre.getId() : null;
    }

    @ManyToOne(cascade = { CascadeType.ALL })
    @JoinColumn(name = "host_id")
    @JsonIgnore
    @ToString.Exclude
    private Infrastructure host;

    @OneToMany(mappedBy = "host")
    @JsonIgnore
    @ToString.Exclude
    private Set<Infrastructure> subHosts = new HashSet<>();

    @ExcelColumn(name="Host Id")
    public Long getHostId() {
        return host!=null ? host.getId() : null;
    }

    @OneToMany(mappedBy = "infrastructure", cascade = CascadeType.ALL)
    @JsonIgnore
    private Set<InfraComp> components;

    @JsonIgnore
    @OneToMany(mappedBy = "infrastructure", cascade = CascadeType.ALL)
    private Set<AppInfra> applications;

    public EntityType getEntityType() {
        return EntityType.INFRASTRUCTURE;
    }

    public String getEntityReference() {
        return this.name;
    }

    public boolean hasCarbonCalcVmRequiredFields(){
        return StringUtils.hasText(recommendedRegion) && StringUtils.hasText(recommendedSize) &&
                StringUtils.hasText(recommendedProvider) && StringUtils.hasText(name);
    }

    public boolean hasCarbonCalcHostRequiredFields(){
        return StringUtils.hasText(processor) && sockets!=null && threads!=null &&
            cores!=null && ram!=null && machineType.equalsIgnoreCase("physical");
    }

    @PreRemove
    public void removeInfrastructure(){
        if (this.applications != null) {
            this.applications.clear();
        } if (this.components != null) {
            this.components.clear();
        } if (this.getHost() != null) {
            this.setHost(null);
        } if (this.getDataCentre() != null) {
            this.setDataCentre(null);
        }
        this.setCustomer(null);
    }

}