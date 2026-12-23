package com.version1.pat.customer.user.authorization;

import com.version1.pat.features.Feature;
import com.version1.pat.features.PATFeatureService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CustomerUserAuthorizationServiceTest {

    @InjectMocks
    private CustomerUserAuthorizationService authorizationService;

    @Mock
    private PATFeatureService patFeatureService;
    @Mock
    private AuthorizationStrategy customerNonAdminAuthorizationStrategy;
    @Mock
    private AuthorizationStrategy customerAdminAuthorizationStrategy;
    @Mock
    private ProceedingJoinPoint joinPoint;
    @Mock
    private MethodSignature signature;

    @Mock
    private AuthorizationsRoles authorizationsRoles;

    @Mock
    private GrantedAuthority grantedAuthority;

    private class MockClass{
        @IsCustomerAdminCheck
        public void AdminMethod(){
            return;
        }
        public void NonAdminMethod(){
            return;
        }
    }
    @BeforeEach
    void setUp() throws Throwable {

        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getParameterNames()).thenReturn(new String[]{"customerId"});
    }

    @Test
    public void whenAdminAuthorizationRequired_thenAdminStrategyUsed() throws Throwable {
        // Arrange
        when(patFeatureService.isEnabled(Feature.CUSTOMER_AUTH_CHECK)).thenReturn(true);
        when(authorizationsRoles.isADFRole()).thenReturn(false);
        when(signature.getMethod()).thenReturn(MockClass.class.getMethod("AdminMethod"));
        when(joinPoint.getArgs()).thenReturn(new Object[]{1L});

        // Act
        authorizationService.authorizeCustomerUser(joinPoint);

        // Assert
        verify(customerAdminAuthorizationStrategy).authorize(joinPoint, 1L);
    }

    @Test
    public void whenNonAdminAuthorizationRequired_thenNonAdminStrategyUsed() throws Throwable {
        // Arrange
        when(patFeatureService.isEnabled(Feature.CUSTOMER_AUTH_CHECK)).thenReturn(true);
        when(authorizationsRoles.isADFRole()).thenReturn(false);
        when(signature.getMethod()).thenReturn(MockClass.class.getMethod("NonAdminMethod"));
        when(joinPoint.getArgs()).thenReturn(new Object[]{1L});

        // Act
        authorizationService.authorizeCustomerUser(joinPoint);

        // Assert
        verify(customerNonAdminAuthorizationStrategy).authorize(joinPoint, 1L);
    }

    @Test
    public void whenCustomAuthCheckDisabled_thenProceedWithoutAuthorization() throws Throwable {
        // Arrange
        when(patFeatureService.isEnabled(Feature.CUSTOMER_AUTH_CHECK)).thenReturn(false);
        when(authorizationsRoles.isADFRole()).thenReturn(false);
        when(joinPoint.getArgs()).thenReturn(new Object[]{1L});

        // Act
        Object result = authorizationService.authorizeCustomerUser(joinPoint);

        // Assert
        verify(joinPoint).proceed();
        verifyNoInteractions(customerAdminAuthorizationStrategy, customerNonAdminAuthorizationStrategy);
        assertNull(result);
    }

    @Test
    public void whenADFAppRole_thenProceedWithoutAuthorization() throws Throwable {
        // Arrange
        when(patFeatureService.isEnabled(Feature.CUSTOMER_AUTH_CHECK)).thenReturn(true);
        when(authorizationsRoles.isADFRole()).thenReturn(true);
        when(joinPoint.getArgs()).thenReturn(new Object[]{1L});

        // Act
        Object result = authorizationService.authorizeCustomerUser(joinPoint);

        // Assert
        verify(joinPoint).proceed();
        verifyNoInteractions(customerAdminAuthorizationStrategy, customerNonAdminAuthorizationStrategy);
        assertNull(result);
    }
    @Test
    public void whenCustomerIdIsMissing_thenApiException() throws Throwable {
        // Arrange
        when(patFeatureService.isEnabled(Feature.CUSTOMER_AUTH_CHECK)).thenReturn(true);
        when(authorizationsRoles.isADFRole()).thenReturn(false);
        when(signature.getParameterNames()).thenReturn(new String[]{"someOtherParam"});
        when(signature.getMethod()).thenReturn(MockClass.class.getMethod("NonAdminMethod"));
        when(joinPoint.getArgs()).thenReturn(new Object[]{});

        // Act
        Object result = authorizationService.authorizeCustomerUser(joinPoint);

        // Assert
        assertTrue(result instanceof ResponseEntity);
        ResponseEntity<?> response = (ResponseEntity<?>) result;
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Developer issue: API is missing customer id argument!", response.getBody());

    }
//
//    // Additional tests can be written to cover other scenarios and exception paths.
//
//    // Dummy test method to use for mocking Method behavior
//    public void exampleTestMethod() {}

}

