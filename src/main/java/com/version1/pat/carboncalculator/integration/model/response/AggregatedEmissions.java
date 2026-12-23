package com.version1.pat.carboncalculator.integration.model.response;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class AggregatedEmissions implements Serializable {
    public String label;
    @JsonProperty(value = "figures")
    public EmissionFigures emissionFigures;
}