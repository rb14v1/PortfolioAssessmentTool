package com.version1.pat.carboncalculator.carbonfootprint;

import javax.persistence.Embedded;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@javax.persistence.Entity
@Table(name = "carbon_footprint")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class CarbonFootprint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Embedded
    private AuditInfo auditInfo;
    private String clientId;
    private float onPremOperationalEmissions;
    private float onPremEmbodiedEmissions;
    private float onPremTotalEmissions;
    private float cloudOperationalEmissions;
    private float cloudEmbodiedEmissions;
    private float cloudTotalEmissions;
    private double operationalEmissionSavings;
    private double embodiedEmissionSavings;
    private double totalSavings;
    private int onPremReductionFactor;
    public int year;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "infrastructure_id")
    @JsonIgnore
    @ToString.Exclude
    private Infrastructure infrastructure;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    @JsonIgnore
    @ToString.Exclude
    private Customer customer;
}
