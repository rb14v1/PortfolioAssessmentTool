package com.version1.pat.customer.portfolio.infrastructure;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InfrastructuresToComponentsLinkingDto {

  Long infrastructureId;
  Long componentId;
  String description;

}
