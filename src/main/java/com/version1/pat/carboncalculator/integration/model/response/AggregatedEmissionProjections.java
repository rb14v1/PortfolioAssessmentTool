package com.version1.pat.carboncalculator.integration.model.response;

import java.io.Serializable;
import java.util.ArrayList;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class AggregatedEmissionProjections implements Serializable {
    public ArrayList<EmissionProjection> emissionProjections;
    public double greenEmission;
    public double greenEmissionSavings;
    public ArrayList<GreenLocationMapping> greenLocationMapping;
    public String label;
}
