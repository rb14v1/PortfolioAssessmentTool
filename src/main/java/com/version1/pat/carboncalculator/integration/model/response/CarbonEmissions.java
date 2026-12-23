package com.version1.pat.carboncalculator.integration.model.response;

import java.io.Serializable;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class CarbonEmissions implements Serializable {
    public float operationalEmissions;
    public float embodiedEmissions;
    public float totalEmissions;
}
