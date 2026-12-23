package com.version1.pat.customer;

import com.version1.pat.customer.businesscapability.CapabilityDto;
import com.version1.pat.customer.portfolio.DtoList;
import com.version1.pat.customer.portfolio.application.ApplicationDto;
import com.version1.pat.customer.portfolio.component.ComponentDto;
import com.version1.pat.customer.portfolio.dependency.DependencyDto;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureDto;
import com.version1.pat.validation.annotations.Derived;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {

    private String customerName;
    private String status;
    private String comment;
    private String targetCloud;
    @Derived
    private AuditInfo auditInfo;
    @Derived
    private DtoList<ApplicationDto> applications;
    @Derived
    private DtoList<InfrastructureDto> infrastructures;
    @Derived
    private DtoList<ComponentDto> components;
    @Derived
    private DtoList<DependencyDto> dependencies;
    @Derived
    private Set<CapabilityDto> businessCapabilities;
    @Derived
    private Boolean isUserCustomerAdmin;
    private String carbonEmissions;

}
