package com.version1.pat.carboncalculator.integration.model.response;

import java.io.Serializable;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class Savings implements Serializable {
    public double totalSavings;
    public double operationalEmissionSavings;
    public double embodiedEmissionSavings;
}
