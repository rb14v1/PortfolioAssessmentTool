package com.version1.pat.customer.migration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MigrationsSummaryDto {

    private String totalProjects;
    private String completedWaves;
    private String totalWaves;
    private String totalApplications;
    private String linkedApplications;
    private String completedApplications;
    private String totalInfrastructures;
    private String linkedInfrastructures;
    private String completedInfrastructures;
    private String totalComponents;
    private String linkedComponents;
    private String completedComponents;
}
