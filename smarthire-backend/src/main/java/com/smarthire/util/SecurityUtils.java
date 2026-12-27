package com.smarthire.util;

import com.smarthire.enums.Role;
import com.smarthire.exception.UnauthorizedOperationException;
import com.smarthire.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Utility helper to safely read the currently authenticated user's identity
 * from Spring Security's SecurityContextHolder.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static CustomUserDetails getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new UnauthorizedOperationException("No authenticated user found in security context");
        }
        return userDetails;
    }

    public static Long getCurrentUserId() {
        return getCurrentUserDetails().getId();
    }

    public static String getCurrentUserEmail() {
        return getCurrentUserDetails().getUsername();
    }

    public static Role getCurrentUserRole() {
        return getCurrentUserDetails().getRole();
    }
}
