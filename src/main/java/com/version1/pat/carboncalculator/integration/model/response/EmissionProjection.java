package com.version1.pat.carboncalculator.integration.model.response;

import java.io.Serializable;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class EmissionProjection implements Serializable {
    public CarbonEmissions onPremEmissions;
    public CarbonEmissions onCloudEmissions;
    public int onPremReductionFactor;
    public Savings savings;
    public int year;
}
