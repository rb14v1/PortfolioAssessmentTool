package com.version1.pat.customer.portfolio.serverdependency;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ServerDependencyDto {

  private Long id;
  private String sourceId;
  private String sourceApp;
  private String sourceIp;
  private String destinationId;
  private String destinationApp;
  private String destinationIp;
  private Long frequency;

}
