package com.version1.pat.customer.portfolio.application.technology;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.lookups.products.ProductCategory;
import com.version1.pat.validation.annotations.Date;
import com.version1.pat.validation.annotations.Derived;
import com.version1.pat.validation.annotations.ProductField;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
@ProductField(category = ProductCategory.TECH, name = "name", version = "version")
public class TechnologyDto {

    @ToString.Include
    private Long id;
    @ToString.Include
    private String name;
    private String version;
    @Derived
    private String healthRagDerived;
    private String supportStatus;
    @Date
    private String endOfLifeDate;
    private Long applicationId;
    @JsonIgnore
    private Application application;
}
