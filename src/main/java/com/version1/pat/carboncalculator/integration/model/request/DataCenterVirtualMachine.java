/*
"dataCenterVirtualMachines": [
    {
      "onPremInstanceName": "string",
      "onPremDataCenter": "string",
      "onPremInstancevCPUs": 1,
      "onPremInstanceMemory": 1,
      "onPremInstanceAvgCPUUsage": 1,
      "onPremInstanceRunningTime": 1,
      "onPremHostProcessor": "string",
      "onPremHostSockets": 0,
      "onPremHostCores": 0,
      "onPremHostThreads": 0,
      "onPremHostMemory": 0,
      "cloudInstanceName": "string",
      "cloudProvider": "string",
      "cloudRegion": "string",
      "cloudRunningTime": 1,
      "cloudAvgCPUUtilisation": 1,
      "onPremInstanceHDDs": 0,
      "onPremInstanceSSDs": 0,
      "cloudHDDs": 0,
      "cloudSSDs": 0
    }
 ]
 */


package com.version1.pat.carboncalculator.integration.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class DataCenterVirtualMachine {
    public String name;
    @JsonProperty(value = "dataCenter")
    public String dataCentre;
    public int vcpUs;
    public int memory;
    public double averageCPUUsage;
    public int runningTime;
    public int hdDs;
    public int ssDs;
    public HostMachine hostMachine;
}
