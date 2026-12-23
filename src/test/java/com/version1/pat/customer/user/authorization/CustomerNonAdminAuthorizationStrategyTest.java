package com.version1.pat.customer.user.authorization;

import com.version1.pat.customer.user.CustomerUser;
import com.version1.pat.customer.user.CustomerUserId;
import com.version1.pat.customer.user.CustomerUsersRepository;
import com.version1.pat.util.AuthUtilsTest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CustomerNonAdminAuthorizationStrategyTest {

    @InjectMocks
    private CustomerNonAdminAuthorizationStrategy authorizationStrategy;

    @Mock
    private CustomerUsersRepository customerUsersRepository;

    @Mock
    private ProceedingJoinPoint joinPoint;

    @BeforeAll
    public static void setUp() {
        AuthUtilsTest.setupMock();
    }

    @Test
    public void whenAuthorizeWithValidUser_thenProceed() throws Throwable {
        // Arrange
        long customerId = 1L;
        CustomerUser mockCustomerUser = new CustomerUser();
        when(customerUsersRepository.findById(any(CustomerUserId.class)))
                .thenReturn(Optional.of(mockCustomerUser));
        when(joinPoint.proceed()).thenReturn(null); // Mock the joinPoint to proceed without actual action

        // Act
        Object result = authorizationStrategy.authorize(joinPoint, customerId);

        // Assert
        verify(joinPoint).proceed();
        assertNull(result);
    }

    @Test
    public void whenAuthorizeWithInvalidUser_thenUnauthorized() throws Throwable {
        // Arrange
        long customerId = 1L;
        when(customerUsersRepository.findById(any(CustomerUserId.class)))
                .thenReturn(Optional.empty());

        // Act
        Object result = authorizationStrategy.authorize(joinPoint, customerId);

        // Assert
        assertTrue(result instanceof ResponseEntity);
        ResponseEntity<?> response = (ResponseEntity<?>) result;
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Unauthorised user access for customer " + customerId + " by user " + AuthUtilsTest.EMAIL, response.getBody());
    }

}
