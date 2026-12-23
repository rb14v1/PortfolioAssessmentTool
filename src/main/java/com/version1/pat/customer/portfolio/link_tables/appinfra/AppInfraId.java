package com.version1.pat.customer.portfolio.link_tables.appinfra;

import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
@EqualsAndHashCode
public class AppInfraId implements Serializable {

  @Column (name = "application_id")
  private Long applicationId;

  @Column (name = "infrastructure_id")
  private Long infrastructureId;

}
