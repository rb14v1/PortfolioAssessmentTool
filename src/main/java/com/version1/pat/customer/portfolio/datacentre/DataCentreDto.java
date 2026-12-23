package com.version1.pat.customer.portfolio.datacentre;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
public class DataCentreDto {

    @ToString.Include
    private Long id;
    @ToString.Include
    private Long customerId;
    private String name;
    private String location;
    private Short carbonIntensity;
    private BigDecimal pue;

}
