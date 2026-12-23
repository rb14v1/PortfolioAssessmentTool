package com.version1.pat.customer.portfolio.application;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationsToDependenciesLinkingDto {

    Long applicationId;
    Long dependencyId;
}
