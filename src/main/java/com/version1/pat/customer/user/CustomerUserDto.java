package com.version1.pat.customer.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerUserDto {

    private String userEmail;
    private Boolean isCustomerAdmin;
}
