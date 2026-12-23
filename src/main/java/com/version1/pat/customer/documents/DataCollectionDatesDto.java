package com.version1.pat.customer.documents;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
public class DataCollectionDatesDto {

    private Date dataCollectionDate;
    private Date serverUtilizationStartDate;
    private Date serverUtilizationEndDate;
    private String totalServerUtilizationDays;
}
