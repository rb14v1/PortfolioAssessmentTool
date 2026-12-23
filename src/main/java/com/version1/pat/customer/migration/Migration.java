package com.version1.pat.customer.migration;

import com.version1.pat.customer.Project;
import com.version1.pat.customer.migration.wave.MigrationWave;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;


@Entity
@Table(name = "migrations")
@Getter
@Setter
@NoArgsConstructor
public class Migration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
  @Fetch(FetchMode.JOIN)
  @JoinColumn(name = "project_id", referencedColumnName = "id")
  private Project project;

  @OneToMany(mappedBy = "migration", cascade = CascadeType.ALL)
  private List<MigrationWave> waves = new ArrayList<>();

  @Column
  @Enumerated(EnumType.STRING)
  private MigrationPlanningStatus planningStatus = MigrationPlanningStatus.NO_PLAN;

  public Migration(Project project) {
    this.project = project;
  }
}
