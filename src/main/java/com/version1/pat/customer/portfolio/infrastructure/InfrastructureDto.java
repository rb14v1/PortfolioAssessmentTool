package com.version1.pat.customer.portfolio.infrastructure;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.portfolio.Dto;
import com.version1.pat.customer.portfolio.Identifier;
import com.version1.pat.customer.portfolio.datacentre.DataCentre;
import com.version1.pat.lookups.products.ProductCategory;
import com.version1.pat.util.UnitUtils;
import com.version1.pat.validation.annotations.*;
import lombok.*;
import org.springframework.util.StringUtils;

import java.util.Set;

import static com.version1.pat.util.UnitUtils.calculatePercentageUsage;
import static com.version1.pat.util.UnitUtils.gigabytesToMegabytes;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
@ProductField(name = "operatingSystem", version = "operatingSystemVersion", category = ProductCategory.OS)
public class InfrastructureDto extends Dto {

    @Percentage
    private String actualMemoryUtilization;
    @Percentage
    private String actualProcessorUtilization;
    @Percentage
    private String actualStorageUtilization;
    @Derived
    @ConfigValue("health_rag")
    private String healthRAGDerived;
    @ConfigValue("cloud_readiness")
    private String cloudReadiness;
    private String cloudReadinessIssues;
    private String comments;
    @Count
    private String cores;
    private String description;
    @Date
    private String endOfSupportDate;
    @Identifier(priority = 3)
    @ConfigValue("environment")
    private String environment;
    @ConfigValue("hosting_location")
    private String hostingLocation;
    @ConfigValue("hypervisor")
    private String hypervisor;
    @ConfigValue("infrastructure_type")
    private String infrastructureType;
    private String ipAddresses;
    private String macAddress;
    @ConfigValue("machine_type")
    private String machineType;
    @ConfigValue("migration_pattern")
    private String migrationPattern;
    private String migrationPatternReconciliationNotes;
    @Monetary
    private String monthlyComputeCost;
    @Monetary
    private String monthlyStorageCost;
    @Identifier(priority = 1)
    @ToString.Include
    private String name;
    @Count
    private String nicCount;
    private String operatingSystem;
    private String operatingSystemVersion;
    @Megabyte
    private String ram;
    private String reasonOutOfScope;
    private String recommendedSize;
    private String recommendedRegion;
    private String recommendedProvider;
    private String recommendedUpTime;
    private String serverOwner;
    @Gigabyte
    private String storage;
    @ConfigValue("server_type")
    private String serverType;
    private String supportGroup;
    @ConfigValue("support_status")
    private String supportStatus;
    private String technicalOwner;
    //Tier storage values come from Azure Migrate, and it is a count of disks in each tier(HDD, SSD, Premium SSD and Ultra SSD)
    @Count
    private String tier1StorageCount; // Ultra SSD
    @Count
    private String tier2StorageCount; // Premium SSD
    @Count
    private String tier3StorageCount; // SSD
    @Count
    private String tier4StorageCount; // HDD
    @Megabyte
    private String usedRam;
    @Gigabyte
    private String usedStorage;
    @Identifier(priority = 2)
    private String vmHost;
    private String targetCloudRegion;
    @Count
    private String cloudUpTime;
    private String cloudProvider;
    private String processor;
    @Count
    private String threads;
    @Count
    private String sockets;
    @Count
    private String hddCount;
    @Count
    private String ssdCount;
    @Count
    private String runningTimeHrsPerDay;
    @Derived
    private Set<Long> linkedApplicationIds;
    @Derived
    private Set<Long> linkedComponentIds;
    private String numOfCpus;
    private Long hostId;
    @JsonIgnore
    private Infrastructure host;
    private Long dataCentreId;
    @JsonIgnore
    private DataCentre dataCentre;

    public void normaliseUnits(DocumentType documentType) {
        switch (documentType) {
            case OFFLINE_TEMPLATE:
            case BESPOKE_DISCOVERY_DATA:
            case AWS_MIGRATION_EVALUATOR:
                this.cores = StringUtils.hasText(this.cores) && StringUtils.hasText(this.numOfCpus) ? UnitUtils.calculateTotalCores(this.numOfCpus, this.cores) : this.cores;
                this.threads = StringUtils.hasText(this.cores) && StringUtils.hasText(this.threads) ? UnitUtils.calculateTotalThreads(this.cores, this.threads) : this.threads;
                break;
            case AZURE_MIGRATE:
                this.usedStorage = UnitUtils.utilisationToGigabyte(this.storage, this.actualStorageUtilization);
                this.usedRam = UnitUtils.utilisationToMegabyte(this.ram, this.actualMemoryUtilization);
                break;
            case MOVERE:
                this.ram = gigabytesToMegabytes(this.ram);
                this.usedRam = gigabytesToMegabytes(this.usedRam);
                this.actualMemoryUtilization = calculatePercentageUsage(this.ram, this.usedRam);
                this.actualStorageUtilization = calculatePercentageUsage(this.storage, this.usedStorage);
                break;
            default:
                throw new ApiException("Unsupported document type");
        }
    }
}
