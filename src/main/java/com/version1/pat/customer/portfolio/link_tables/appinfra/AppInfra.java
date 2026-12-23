package com.version1.pat.customer.portfolio.link_tables.appinfra;

import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import javax.persistence.*;

@Entity
@Getter
@Setter
@Table(name = "infrastructure_application")
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AppInfra {

  @EmbeddedId
  @EqualsAndHashCode.Include
  private AppInfraId id = new AppInfraId();

  @ManyToOne(fetch = FetchType.LAZY)
  @MapsId("applicationId")
  @JoinColumn(name = "application_id")
  private Application application;

  @ManyToOne(fetch = FetchType.LAZY)
  @MapsId("infrastructureId")
  @JoinColumn(name = "infrastructure_id")
  private Infrastructure infrastructure;

  @Column
  private String description;

}
