package com.version1.pat.customer.portfolio.link_tables.appcomp;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
@EqualsAndHashCode
public class AppCompId implements Serializable {

  @Column(name = "application_id")
  private Long applicationId;

  @Column (name = "component_id")
  private Long componentId;
}
