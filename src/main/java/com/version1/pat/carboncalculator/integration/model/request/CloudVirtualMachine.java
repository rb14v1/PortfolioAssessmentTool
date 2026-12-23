package com.version1.pat.carboncalculator.integration.model.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class CloudVirtualMachine {
    public String uniqueId;
    public String name;
    public String provider;
    public String region;
    public int runningTime;
    public double avgCPUUtilisation;
    public int hdDs;
    public int ssDs;
}
