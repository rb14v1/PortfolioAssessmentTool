package com.version1.pat.customer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.migration.Migration;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "projects")
@Getter
@Setter
public class Project {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ProjectType type;

  @Column(name = "atlas_project_code")
  private Integer atlasProjectCode;

  @Column(name = "atlas_project_name")
  private String atlasProjectName;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_id")
  @JsonIgnore
  private Customer customer;

  @JsonIgnore
  @OneToOne(mappedBy = "project", cascade = CascadeType.ALL)
  private Migration migration;
}
