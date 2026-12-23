package com.version1.pat.customer.user.authorization;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Aspect
@Slf4j
class CustomerUserAuthorizationAspect {

    @Autowired
    private CustomerUserAuthorizationService customerUserAuthorizationService;

    @Pointcut("execution(public * com.version1.pat..*.*(..))")
    private void anyPublicPATOperation() {}

    @Pointcut("within(@org.springframework.web.bind.annotation.RestController *)")
    public void restController() {}

    @Pointcut("@annotation(com.version1.pat.customer.user.authorization.ExcludeFromAuthorisationCheck)")
    public void excludedFromAuth() {}

    @Around("restController() && anyPublicPATOperation() && !excludedFromAuth()")
    public Object customerUserAuthorisation(ProceedingJoinPoint joinPoint) throws Throwable {
        return customerUserAuthorizationService.authorizeCustomerUser(joinPoint);
    }


}
