package com.fleet.auth.application.dto;

import java.util.Set;

/**
 * DTO for authentication response.
 */
public record AuthResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    Long expiresIn,
    UserInfo user
) {
    public record UserInfo(
        String id,
        String email,
        String name,
        String tenantId,
        Set<String> roles
    ) {
    }
}

