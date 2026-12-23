package com.version1.pat.customer.businesscapability;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubCapabilitiesToAppLinkingDto {

    Long subCapabilityId;
    Long applicationId;
    String comments;
}
