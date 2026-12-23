package com.version1.pat.customer.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.Customer;
import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "customer_users")
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerUser {

    @EmbeddedId
    private CustomerUserId id = new CustomerUserId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("customerId")
    @JoinColumn(name = "customer_id", insertable = false, updatable = false)
    @JsonIgnore
    private Customer customer;

    @Column(name = "user_email", insertable = false, updatable = false)
    @JsonIgnore
    private String userEmail;

    @Column(name = "is_customer_admin")
    private Boolean isCustomerAdmin;
}
