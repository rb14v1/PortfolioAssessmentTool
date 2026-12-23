package com.version1.pat.customer.user;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;

@Getter
@Setter
@Embeddable
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerUserId implements Serializable {

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "user_email")
    private String userEmail;
}
