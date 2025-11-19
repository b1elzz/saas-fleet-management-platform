cpackage com.fleet.auth.application.usecase;

import com.fleet.auth.application.dto.AuthResponse;
import com.fleet.auth.application.dto.RefreshTokenRequest;
import com.fleet.auth.domain.model.User;
import com.fleet.auth.domain.repository.UserRepository;
import com.fleet.auth.domain.service.JwtTokenProvider;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Use case for token refresh.
 * Generates new access and refresh tokens from a valid refresh token.
 */
public class RefreshTokenUseCase {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public RefreshTokenUseCase(
            UserRepository userRepository,
            JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthResponse execute(RefreshTokenRequest request) {
        // Validate refresh token
        Map<String, Object> claims;
        try {
            claims = jwtTokenProvider.validateToken(request.refreshToken());
        } catch (JwtTokenProvider.InvalidTokenException e) {
            throw new InvalidTokenException("Invalid refresh token");
        }

        // Extract user and tenant IDs
        UUID userId = jwtTokenProvider.getUserIdFromToken(request.refreshToken());
        UUID tenantId = jwtTokenProvider.getTenantIdFromToken(request.refreshToken());

        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidTokenException("User not found"));

        // Verify user is active
        if (!user.isActive()) {
            throw new UserInactiveException("User is inactive");
        }

        // Verify tenant matches
        if (!user.getTenantId().equals(tenantId)) {
            throw new InvalidTokenException("Token tenant mismatch");
        }

        // Get user roles
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName())
                .collect(Collectors.toSet());

        // Generate new tokens
        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(),
                tenantId,
                user.getEmail().getValue(),
                roles
        );
        String refreshToken = jwtTokenProvider.generateRefreshToken(
                user.getId(),
                tenantId
        );

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                86400L, // 24 hours
                new AuthResponse.UserInfo(
                        user.getId().toString(),
                        user.getEmail().getValue(),
                        user.getName(),
                        tenantId.toString(),
                        roles
                )
        );
    }

    public static class InvalidTokenException extends RuntimeException {
        public InvalidTokenException(String message) {
            super(message);
        }
    }

    public static class UserInactiveException extends RuntimeException {
        public UserInactiveException(String message) {
            super(message);
        }
    }
}

