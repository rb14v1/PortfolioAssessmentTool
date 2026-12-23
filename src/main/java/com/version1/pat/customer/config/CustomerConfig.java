package com.version1.pat.customer.config;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.Customer;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.*;

/**
 * This method is used to store all default and custom config values, which are used across
 * entities
 * <p>
 * <b>This class is used to store the configuration data relevant to this Customer. The
 * CustomerConfig entries are created when the Customer is created, based on a set of default
 * values. These can then be overridden based on the customer's config. There are two use cases :
 * </b>
 * <p>
 * 1. Find a matching config value based on an exact key match. For example, what is the standard
 * environment name for Prod? A customer might use a different alias but internally we want a
 * standard name so that we can use that in our rules etc. This table allows us to match that custom
 * name to the standard name by finding the value using a search filter such as where
 * type="environment" and key="{Custom value}"
 * <p>
 * 2. Find a matching config value based on a range match. For example, if there is between 10 & 20
 * VMs, then we set a priority rating of high. In that case we're not using the key column in the
 * where clause but instead saying where type="countOfVMs" and X between min and max
 * <p>
 * Where "type" specifies the type of config : "environment", "machine-type", "support-status" etc
 * <p>
 * "key" specifies the standard set of values which are present for that particular config type :
 * "PROD", "STG", "in-support" etc
 * <p>
 * "value" specifies user defined values for that particular config type : "Production" , "Staging",
 * "In support status" etc
 * <p>
 * "min" & "max" will define boundary limit present for that particular config type : "example : a
 * config type "support-status" which is having value as "in-support",  min as "10" & max as "20",
 * if this config referred in sever entity, then set "cloudReadiness" column of server as "RED"
 * <p>
 * "description" will provide brief description of the config
 * <p>
 * "sortOrder" will provide a numeric value which will be helpful to sort config's while displaying
 * it in UI
 */

@Entity
@Table(name = "customer_configs")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class CustomerConfig {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_id", nullable = true)
  @JsonIgnore
  private Customer customer;

  @Column(columnDefinition = "text")
  private String type;

  @Column(columnDefinition = "text")
  private String code;

  @Column(nullable = true)
  private Integer min;

  @Column(nullable = true)
  private Integer max;

  @Column(nullable = true)
  private Short rating;

  @Column(columnDefinition = "text")
  private String label;

  @Column(columnDefinition = "text", nullable = true)
  private String description;

  @Column(nullable = true)
  private Short sortOrder;

}