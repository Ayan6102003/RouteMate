
package com.example.Route.service;

import com.example.Route.security.CustomUserDetails;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    // Get currently authenticated user
    public CustomUserDetails getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof CustomUserDetails)) {

            throw new IllegalStateException(
                    "No authenticated user found"
            );
        }

        return (CustomUserDetails) authentication.getPrincipal();
    }

    // Get current user's database ID
    public Long getCurrentUserId() {
        return getCurrentUser().getUserId();
    }

    // Get current user's email
    public String getCurrentUserEmail() {
        return getCurrentUser().getUsername();
    }

    // Get current user's role
    public String getCurrentUserRole() {
        return getCurrentUser().getRole();
    }
}
