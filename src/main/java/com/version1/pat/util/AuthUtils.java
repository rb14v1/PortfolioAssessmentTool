package com.version1.pat.util;

import com.version1.pat.customer.documents.Document;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public abstract class AuthUtils {

    public static Map<String, String> getUserDetailsFromToken() {
        Map<String, String> userDetails = new HashMap<>();
        Jwt principal = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(principal.getClaimAsString("name") != null){
            userDetails.put("userName", principal.getClaimAsString("name"));
            userDetails.put("userEmail", principal.getClaimAsString("preferred_username"));
        }
        return userDetails;
    }

    public static String getLoggedInUserEmail() {
        return getUserDetailsFromToken().get("userEmail");
    }

    public static String getUserEmail(Optional<Document> associatedDocument) {
        return associatedDocument.isPresent() ? associatedDocument.get().getAuditInfo().getCreatedBy() :
            AuthUtils.getLoggedInUserEmail();
    }

    public static boolean isUserRole() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("APPROLE_access_as_user"));
    }

}
