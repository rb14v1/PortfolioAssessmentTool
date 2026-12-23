package com.version1.pat.customer.portfolio.link_tables.appcomp;

import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.component.Component;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Getter
@Setter
@Table(name = "component_application")
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class AppComp {

  @EmbeddedId
  @EqualsAndHashCode.Include
  private AppCompId id = new AppCompId();

  @ManyToOne(fetch = FetchType.LAZY)
  @MapsId("applicationId")
  @JoinColumn(name = "application_id")
  private Application application;

  @ManyToOne(fetch = FetchType.LAZY)
  @MapsId("componentId")
  @JoinColumn(name = "component_id")
  private Component component;

  @Column
  private String description;

}
