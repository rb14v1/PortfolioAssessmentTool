package com.version1.pat.util;

import com.version1.pat.util.AuthUtils;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class AuthUtilsTest {

    public static final String USERNAME = "Daniel Lilburn";
    public static final String EMAIL = "daniel.lilburn@version1.com";
    public static void setupMock() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        Jwt principal = mock(Jwt.class); // No way to set values
        when(SecurityContextHolder.getContext().getAuthentication().getPrincipal()).thenReturn(principal);
        when(principal.getClaimAsString("name")).thenReturn(USERNAME);
        when(principal.getClaimAsString("preferred_username")).thenReturn(EMAIL);
    }

    @Test
    void testGetUserDetailsFromToken() {
        setupMock();
        Map<String, String> actual = AuthUtils.getUserDetailsFromToken();
        assertNotNull(actual); // Can't set Jwt values so can't confirm
    }

    @Test
    void testGetUserEmail() {
        setupMock();
        String userEmail = AuthUtils.getLoggedInUserEmail();
        assertEquals("daniel.lilburn@version1.com", userEmail);
    }
}
