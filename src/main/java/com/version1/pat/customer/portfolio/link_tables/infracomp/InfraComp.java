package com.version1.pat.customer.portfolio.link_tables.infracomp;

import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import javax.persistence.*;

@Entity
@Getter
@Setter
@Table(name = "component_infrastructure")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class InfraComp {

  @EmbeddedId
  @EqualsAndHashCode.Include
  private InfraCompId id = new InfraCompId();

  @ManyToOne(fetch = FetchType.LAZY)
  @MapsId("componentId")
  @JoinColumn(name = "component_id")
  private Component component;

  @ManyToOne(fetch = FetchType.LAZY)
  @MapsId("infrastructureId")
  @JoinColumn(name = "infrastructure_id")
  private Infrastructure infrastructure;

  @Column
  private String description;

}
