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
public class Workload {

    @JsonProperty(value = "dataCenterVirtualMachine")
    public DataCenterVirtualMachine dataCenterVirtualMachine;
    public CloudVirtualMachine cloudVirtualMachine;
}
