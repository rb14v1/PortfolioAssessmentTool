package com.version1.pat.customer.portfolio.link_tables.infracomp;

import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
@EqualsAndHashCode
public class InfraCompId implements Serializable {

  @Column(name = "component_id")
  private Long componentId;

  @Column (name = "infrastructure_id")
  private Long infrastructureId;

}
