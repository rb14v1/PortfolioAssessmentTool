package com.version1.pat.carboncalculator.integration.model.response;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class GreenLocationMapping{
    public String provider;
    public String currentLocation;
    public String greenLocation;
}
