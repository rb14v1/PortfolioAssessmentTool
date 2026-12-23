package com.version1.pat.customer.businesscapability;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class SubCapabilityAppId implements Serializable {

    @Column(name = "application_id")
    private Long applicationId;

    @Column (name = "sub_capability_id")
    private Long subCapabilityId;

}
