package com.version1.pat.customer.user.authorization;

import org.aspectj.lang.ProceedingJoinPoint;

interface AuthorizationStrategy {
    Object authorize(ProceedingJoinPoint joinPoint, long customerId) throws Throwable;
}

