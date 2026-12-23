package com.version1.pat.boot.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.text.SimpleDateFormat;
import java.util.Date;

import static com.version1.pat.util.DateUtils.DATE_TIME_FORMAT;

@Getter
@Setter
@AllArgsConstructor
public class ErrorResponse {

  @JsonFormat(pattern = DATE_TIME_FORMAT)
  private Date timestamp;
  private String message;
  private String details;

  @JsonProperty
  public String getTimestampFormatted() {
    return new SimpleDateFormat(DATE_TIME_FORMAT).format(timestamp);
  }
}
