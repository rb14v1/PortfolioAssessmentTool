package com.version1.pat.carboncalculator.integration.model.response;

import java.io.Serializable;
import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class EmissionFigures implements Serializable {
    @JsonProperty(value = "onPremEmissions")
    public CarbonEmissions onPremEmissions;
    @JsonProperty(value = "onCloudEmissions")
    public CarbonEmissions onCloudEmissions;
    @JsonProperty(value = "greenEmissions")
    public CarbonEmissions greenEmissions;
    public ArrayList<LocationMapping> locationMapping;
}
