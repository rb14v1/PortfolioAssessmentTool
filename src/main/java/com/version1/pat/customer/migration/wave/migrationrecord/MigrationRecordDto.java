package com.version1.pat.customer.migration.wave.migrationrecord;

import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.validation.annotations.Enum;
import com.version1.pat.validation.annotations.WholeNumber;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MigrationRecordDto {
  @WholeNumber
  private String id;
  @WholeNumber
  private String portfolioEntityId;
  @WholeNumber
  private String waveId;
  @WholeNumber
  private String newWaveId;

  @Enum(enumClass = EntityType.class)
  private String portfolioEntityType;

  @Enum(enumClass = MigrationStatus.class)
  private String status;

}
