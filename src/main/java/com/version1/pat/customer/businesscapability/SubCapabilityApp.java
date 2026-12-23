package com.version1.pat.customer.businesscapability;

import com.version1.pat.customer.portfolio.application.Application;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Getter
@Setter
@Table(name = "sub_capabilities_app")
@NoArgsConstructor
public class SubCapabilityApp {

    @EmbeddedId
    private SubCapabilityAppId subCapabilityAppId = new SubCapabilityAppId();

    @ManyToOne
    @MapsId("applicationId")
    @JoinColumn(name = "application_id")
    private Application application;

    @ManyToOne
    @MapsId("subCapabilityId")
    @JoinColumn(name = "sub_capability_id")
    private SubCapability subCapability;

    @Column
    private String comments;



}
