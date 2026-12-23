package com.version1.pat.customer.portfolio.serverdependency;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "server_dependencies")
@Getter
@Setter
public class ServerDependency {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
  private long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_id")
  @JsonIgnore
  private Customer customer;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "source_server_id")
  @JsonIgnore
  private Infrastructure source;

  @Column
  private String sourceIp;

  @Column
  private String sourceApp;

  @Column
  private String sourceProcess;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "destination_server_id")
  @JsonIgnore
  private Infrastructure destination;

  @Column
  private String destinationIp;

  @Column
  private String destinationApp;

  @Column
  private long  destinationPort;

}
