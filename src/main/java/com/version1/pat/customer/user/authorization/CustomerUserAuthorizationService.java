package com.version1.pat.customer.user.authorization;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.features.Feature;
import com.version1.pat.features.PATFeatureService;
import com.version1.pat.util.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.OptionalInt;
import java.util.stream.IntStream;

@Component
@Slf4j
class CustomerUserAuthorizationService {

    @Autowired
    private PATFeatureService patFeatureService;
    @Autowired
    private AuthorizationsRoles authorizationsRoles;
    @Autowired
    private AuthorizationStrategy customerNonAdminAuthorizationStrategy;
    @Autowired
    private AuthorizationStrategy customerAdminAuthorizationStrategy;

    public Object authorizeCustomerUser(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            if(isAdminAuthorizationRequired(joinPoint)) {
                return customerAdminAuthorizationStrategy.authorize(joinPoint, getCustomerIdFromJoinPoint(joinPoint));
            }
            else if(isAuthorizationRequired()) {
                return customerNonAdminAuthorizationStrategy.authorize(joinPoint, getCustomerIdFromJoinPoint(joinPoint));
            }
        }
        catch (ApiException apiEx){
            log.error(apiEx.getMessage());
            return new ResponseEntity<>("Developer issue: API is missing customer id argument!", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        catch (Exception ex){
            log.error(ex.getMessage());
            return new ResponseEntity<>("Unknown internal server error!", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        return  joinPoint.proceed();
    }

    private boolean isAuthorizationRequired() {
        return patFeatureService.isEnabled(Feature.CUSTOMER_AUTH_CHECK) && !authorizationsRoles.isADFRole();
    }

    private boolean isAdminAuthorizationRequired(ProceedingJoinPoint joinPoint) {
        return isAuthorizationRequired() && isMethodAnnotatedWithIsCustomerAdminCheck(joinPoint);
    }

    private boolean isMethodAnnotatedWithIsCustomerAdminCheck(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        return signature.getMethod().isAnnotationPresent(IsCustomerAdminCheck.class);
    }

    private long getCustomerIdFromJoinPoint(ProceedingJoinPoint joinPoint) throws Throwable {
        final MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        final String[] parameterNames = signature.getParameterNames();

        OptionalInt idx =
                IntStream.range(0, parameterNames.length)
                        .filter(i -> parameterNames[i].equals("customerId"))
                        .findFirst();

        if(idx.isEmpty()) throw new ApiException("Developer issue: API is missing customer id argument");

        return (Long)joinPoint.getArgs()[idx.getAsInt()];
    }


}
