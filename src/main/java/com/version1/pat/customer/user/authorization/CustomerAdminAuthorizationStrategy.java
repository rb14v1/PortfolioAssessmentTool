package com.version1.pat.customer.user.authorization;

import com.version1.pat.customer.user.CustomerUser;
import com.version1.pat.customer.user.CustomerUserId;
import com.version1.pat.customer.user.CustomerUsersRepository;
import com.version1.pat.util.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
class CustomerAdminAuthorizationStrategy implements AuthorizationStrategy {
    @Autowired
    private CustomerUsersRepository customerUsersRepository;

    @Override
    public Object authorize(ProceedingJoinPoint joinPoint, long customerId) throws Throwable {

        String userEmail = AuthUtils.getLoggedInUserEmail();
        Optional<CustomerUser> customerUser =
                customerUsersRepository.findById(
                        CustomerUserId.builder().customerId(customerId).userEmail(userEmail).build());

        if (customerUser.isEmpty() || !(customerUser.stream().map(CustomerUser::getIsCustomerAdmin).findAny().get())) {
            log.error("Unauthorised admin access for customer " + customerId + " by user " + userEmail);
            return new ResponseEntity<>("Unauthorised admin access for customer " + customerId + " by user " + userEmail, HttpStatus.UNAUTHORIZED);
        }

        return joinPoint.proceed();
    }
}
