package com.version1.pat.customer;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Embeddable;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static com.version1.pat.util.DateUtils.DATE_TIME_FORMAT;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class AuditInfo {

  @Column
  private String createdBy;

  @Column
  private String modifiedBy;

  @Column
  @JsonFormat(pattern = DATE_TIME_FORMAT)
  private LocalDateTime createdDate;

  @Column
  @JsonFormat(pattern = DATE_TIME_FORMAT)
  private LocalDateTime lastModifiedDate;

  public AuditInfo(String createdBy, LocalDateTime createdDate) {
    this.createdBy = createdBy;
    this.createdDate = createdDate;
    this.modifiedBy = createdBy;
    this.lastModifiedDate = createdDate;
  }
}
