package com.version1.pat.customer.migration;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MigrationWiseSummaryDto extends MigrationsSummaryDto {

    private String projectId;
    private String projectName;
    private String projectCode;
    private String migrationType;
}
