package com.version1.pat.customer.migration;

import com.version1.pat.validation.annotations.Enum;
import com.version1.pat.validation.annotations.WholeNumber;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MigrationDto {

    @WholeNumber
    private String atlasProjectCode;

    private String atlasProjectName;

    @Enum(enumClass = MigrationPlanningStatus.class)
    private String planningStatus;
}
