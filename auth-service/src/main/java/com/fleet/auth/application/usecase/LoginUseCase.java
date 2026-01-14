package com.fleet.auth.application.usecase;

import com.fleet.auth.application.dto.AuthResponse;
import com.fleet.auth.application.dto.LoginRequest;
import com.fleet.auth.domain.model.Email;
import com.fleet.auth.domain.model.User;
import com.fleet.auth.domain.event.UserLoggedInEvent;
import com.fleet.auth.domain.repository.TenantRepository;
import com.fleet.auth.domain.repository.UserRepository;
import com.fleet.auth.domain.service.DomainEventPublisher;
import com.fleet.auth.domain.service.JwtTokenProvider;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Use case for user login.
 * Authenticates a user and generates JWT tokens.
 */
public class LoginUseCase {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final DomainEventPublisher eventPublisher;

    public LoginUseCase(
            UserRepository userRepository,
            TenantRepository tenantRepository,
            JwtTokenProvider jwtTokenProvider,
            DomainEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.eventPublisher = eventPublisher;
    }

    public AuthResponse execute(LoginRequest request) {
        UUID tenantId;
        try {
            tenantId = UUID.fromString(request.tenantId());
        } catch (IllegalArgumentException e) {
            throw new InvalidCredentialsException("Invalid tenant ID");
        }

        // Verify tenant exists and is active
        var tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid tenant"));

        if (!tenant.isActive()) {
            throw new TenantInactiveException("Tenant is inactive");
        }

        // Find user by email and tenant
        Email email = Email.of(request.email());
        User user = userRepository.findByEmailAndTenantId(email.getValue(), tenantId)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));

        // Verify user is active
        if (!user.isActive()) {
            throw new UserInactiveException("User is inactive");
        }

        // Verify password
        if (!user.verifyPassword(request.password())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        // Record login
        user.recordLogin();
        userRepository.save(user);

        // Publish user logged in event
        eventPublisher.publish(UserLoggedInEvent.of(
            user.getId(),
            tenantId,
            user.getEmail().getValue(),
            user.getLastLoginAt()
        ));

        // Get user roles
        Set<String> roles = user.getRoles().stream()
                .map(role -> role.getName())
                .collect(Collectors.toSet());

        // Generate tokens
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

    public static class InvalidCredentialsException extends RuntimeException {
        public InvalidCredentialsException(String message) {
            super(message);
        }
    }

    public static class TenantInactiveException extends RuntimeException {
        public TenantInactiveException(String message) {
            super(message);
        }
    }

    public static class UserInactiveException extends RuntimeException {
        public UserInactiveException(String message) {
            super(message);
        }
    }
}

