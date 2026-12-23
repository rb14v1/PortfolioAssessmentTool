/*
{
  "clientId": "ea817fd4-fcef-42f6-a68f-3524d7c3bd82",
  "defaultCloudDataCenter": {
    "provider": "string",
    "region": "string",
    "avgCPUUtilisation": 1
  },
  "label": "string",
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
  ],
  "onPremDataCenters": [
    {
      "name": "string",
      "carbonIntensity": 0,
      "pue": 1
    }
  ]
}
 */
package com.version1.pat.carboncalculator.integration.model.request;

import java.util.ArrayList;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.json.JSONObject;

@Setter
@NoArgsConstructor
@ToString
public class EmissionsCalculationRequest {
    public String label;
    @JsonProperty(value = "dataCenters")
    public ArrayList<DataCentre> dataCentres;
    public ArrayList<Workload> workloads;
}
