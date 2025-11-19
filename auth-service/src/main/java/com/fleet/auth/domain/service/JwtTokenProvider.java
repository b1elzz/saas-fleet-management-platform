package com.fleet.auth.domain.service;

import java.util.Map;
import java.util.UUID;

/**
 * Port for JWT Token Provider.
 * Defines the contract for JWT token generation and validation.
 */
public interface JwtTokenProvider {

    /**
     * Generates an access token for a user.
     *
     * @param userId the user ID
     * @param tenantId the tenant ID
     * @param email the user email
     * @param roles the user roles
     * @return the generated access token
     */
    String generateAccessToken(UUID userId, UUID tenantId, String email, java.util.Set<String> roles);

    /**
     * Generates a refresh token for a user.
     *
     * @param userId the user ID
     * @param tenantId the tenant ID
     * @return the generated refresh token
     */
    String generateRefreshToken(UUID userId, UUID tenantId);

    /**
     * Validates a token and extracts claims.
     *
     * @param token the token to validate
     * @return the token claims if valid
     * @throws InvalidTokenException if the token is invalid
     */
    Map<String, Object> validateToken(String token);

    /**
     * Extracts the user ID from a token.
     *
     * @param token the token
     * @return the user ID
     */
    UUID getUserIdFromToken(String token);

    /**
     * Extracts the tenant ID from a token.
     *
     * @param token the token
     * @return the tenant ID
     */
    UUID getTenantIdFromToken(String token);

    /**
     * Checks if a token is expired.
     *
     * @param token the token to check
     * @return true if expired, false otherwise
     */
    boolean isTokenExpired(String token);

    class InvalidTokenException extends RuntimeException {
        public InvalidTokenException(String message) {
            super(message);
        }

        public InvalidTokenException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}

