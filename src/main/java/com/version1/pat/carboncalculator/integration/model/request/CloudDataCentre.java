/*
defaultCloudDataCenter": {
    "provider": "string",
    "region": "string",
    "avgCPUUtilisation": 1
}
*/

package com.version1.pat.carboncalculator.integration.model.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class CloudDataCentre {
    public String provider;
    public String region;
    public int avgCPUUtilisation;
}

