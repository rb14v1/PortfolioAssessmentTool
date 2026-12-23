package com.version1.pat.customer.businesscapability;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.Customer;
import lombok.*;

import javax.persistence.*;
import java.util.Set;

@Entity
@Table(name = "business_capabilities")
@Getter
@Setter
@NoArgsConstructor
public class BusinessCapability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column
    private String name;

    @Column
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    @JsonIgnore
    private Customer customer;

    @JsonIgnore
    @OneToMany(mappedBy = "businessCapability", cascade = CascadeType.ALL)
    private Set<SubCapability> subCapabilities;


}
