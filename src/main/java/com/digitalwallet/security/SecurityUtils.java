package com.digitalwallet.security;

import com.digitalwallet.config.JwtProperties;
import com.digitalwallet.domain.enums.Role;
import com.digitalwallet.exception.AccessDeniedException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import io.jsonwebtoken.security.Keys;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UserPrincipal getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw new AccessDeniedException("Authentication required");
        }
        return principal;
    }

    public static boolean isAdmin() {
        return getCurrentUser().getRole() == Role.ADMIN;
    }

    public static void assertOwnerOrAdmin(UUID resourceUserId) {
        UserPrincipal current = getCurrentUser();
        if (current.getRole() != Role.ADMIN && !current.getId().equals(resourceUserId)) {
            throw new AccessDeniedException("Access denied for user: " + resourceUserId);
        }
    }

    public static SecretKey signingKey(JwtProperties jwtProperties) {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
