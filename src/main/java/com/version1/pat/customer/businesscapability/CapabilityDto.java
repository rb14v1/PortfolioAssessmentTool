package com.version1.pat.customer.businesscapability;

import com.version1.pat.validation.annotations.Derived;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
public class CapabilityDto {

    private Long id;
    private String name;
    private String description;
    @Derived
    private Set<SubCapability> linkedSubCapabilities;
}
