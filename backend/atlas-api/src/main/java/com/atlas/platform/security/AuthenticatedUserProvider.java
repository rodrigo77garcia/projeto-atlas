package com.atlas.platform.security;

import com.atlas.platform.exception.BusinessException;
import com.atlas.platform.exception.ErrorCode;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedUserProvider {

    public UUID currentUserUuid() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw unauthenticated();
        }

        String principal = authentication.getName();
        if (principal == null || principal.isBlank()) {
            throw unauthenticated();
        }

        try {
            return UUID.fromString(principal);
        } catch (IllegalArgumentException exception) {
            throw unauthenticated();
        }
    }

    private BusinessException unauthenticated() {
        return new BusinessException(
                ErrorCode.IDENTITY_003,
                HttpStatus.UNAUTHORIZED,
                "Authenticated user is invalid or missing.");
    }
}
