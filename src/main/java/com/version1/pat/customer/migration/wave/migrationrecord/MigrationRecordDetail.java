package com.version1.pat.customer.migration.wave.migrationrecord;

import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.validation.annotations.Enum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MigrationRecordDetail {

  private Long id;
  private String name;
  private Long portfolioEntityId;
  private String environment;
  @Enum(enumClass = EntityType.class)
  private String portfolioEntityType;

  @Enum(enumClass = MigrationStatus.class)
  private String status;
}
