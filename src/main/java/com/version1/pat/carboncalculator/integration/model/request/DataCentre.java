/*
"onPremDataCenters": [
    {
      "name": "string",
      "carbonIntensity": 0,
      "pue": 1
    }
]
 */

package com.version1.pat.carboncalculator.integration.model.request;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class DataCentre {
    public String name;
    public int carbonIntensity;
    public BigDecimal pue;
}
