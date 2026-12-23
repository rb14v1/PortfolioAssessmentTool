package com.version1.pat.customer.migration.wave;

import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import com.version1.pat.validation.annotations.Date;
import com.version1.pat.validation.annotations.Enum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MigrationWaveDto
{
    private String name;

    @Enum(enumClass = MigrationStatus.class)
    private String status;

    @Date
    private String predictedStartDate;

    @Date
    private String predictedEndDate;

    @Date
    private String actualStartDate;

    @Date
    private String actualEndDate;
}
