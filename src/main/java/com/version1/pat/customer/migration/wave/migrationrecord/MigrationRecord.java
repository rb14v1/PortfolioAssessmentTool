package com.version1.pat.customer.migration.wave.migrationrecord;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.migration.wave.MigrationWave;
import com.version1.pat.customer.portfolio.EntityType;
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
import javax.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "migration_records")
@Getter
@Setter
@NoArgsConstructor
public class MigrationRecord {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private EntityType portfolioEntityType;

  @Column(nullable = false)
  private Long portfolioEntityId;

  @Enumerated(EnumType.STRING)
  @Column
  private MigrationStatus status;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "migration_wave_id", nullable = false)
  @JsonIgnore
  private MigrationWave migrationWave;
}
