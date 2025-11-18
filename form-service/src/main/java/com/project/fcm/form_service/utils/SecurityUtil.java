package com.project.fcm.form_service.utils;

import com.project.fcm.form_service.models.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

public class SecurityUtil {

    public static Optional<UUID> getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            return Optional.empty();
        }

        Object principal = auth.getPrincipal();

        if (principal instanceof String s && !s.equals("anonymousUser")) {
            try {
                return Optional.of(UUID.fromString(s));
            } catch (IllegalArgumentException e) {
                return Optional.empty();
            }
        }

        return Optional.empty();
    }

    public static String getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user found");
        }

        return auth.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .findFirst()
                .orElse(null);
    }
    // public static UUID getCurrentUserId() {
    // Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    // if (auth == null || !(auth.getPrincipal() instanceof User)) {
    // throw new IllegalStateException("No authenticated user found");
    // }
    // User user = (User) auth.getPrincipal();
    // return user.getId();
    // }

    public static String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User)) {
            throw new IllegalStateException("No authenticated user found");
        }
        User user = (User) auth.getPrincipal();
        return user.getEmail();
    }

    // public static String getCurrentUserRole() {
    // Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    // if (auth == null || !(auth.getPrincipal() instanceof User)) {
    // throw new IllegalStateException("No authenticated user found");
    // }
    // User user = (User) auth.getPrincipal();
    // return user.getRole().getName();
    // }

    public static boolean hasRole(Authentication auth, String roleName) {
        if (auth == null)
            return false;
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(r -> r.equalsIgnoreCase(roleName));
    }
}
