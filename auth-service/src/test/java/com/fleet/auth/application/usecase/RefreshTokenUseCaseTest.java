package com.fleet.auth.application.usecase;

import com.fleet.auth.application.dto.AuthResponse;
import com.fleet.auth.application.dto.RefreshTokenRequest;
import com.fleet.auth.domain.model.Email;
import com.fleet.auth.domain.model.Password;
import com.fleet.auth.domain.model.Role;
import com.fleet.auth.domain.model.User;
import com.fleet.auth.domain.repository.UserRepository;
import com.fleet.auth.domain.service.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RefreshTokenUseCase Tests")
class RefreshTokenUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private RefreshTokenUseCase refreshTokenUseCase;

    private RefreshTokenRequest request;
    private User user;
    private Role adminRole;
    private String refreshToken;
    private UUID userId;
    private UUID tenantId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        tenantId = UUID.randomUUID();
        refreshToken = "valid-refresh-token";

        user = new User(
            tenantId,
            "John Doe",
            Email.of("john@acme.com"),
            Password.create("password123")
        );
        user.setId(userId);

        adminRole = new Role("ADMIN", "Administrator");
        adminRole.setId(1L);
        user.assignRole(adminRole);

        request = new RefreshTokenRequest(refreshToken);
    }

    @Test
    @DisplayName("Should refresh tokens successfully with valid refresh token")
    void shouldRefreshTokensSuccessfullyWithValidRefreshToken() {
        // Given
        when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(Map.of());
        when(jwtTokenProvider.getUserIdFromToken(refreshToken)).thenReturn(userId);
        when(jwtTokenProvider.getTenantIdFromToken(refreshToken)).thenReturn(tenantId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateAccessToken(any(), any(), any(), any()))
            .thenReturn("new-access-token");
        when(jwtTokenProvider.generateRefreshToken(any(), any()))
            .thenReturn("new-refresh-token");

        // When
        AuthResponse response = refreshTokenUseCase.execute(request);

        // Then
        assertNotNull(response);
        assertEquals("new-access-token", response.accessToken());
        assertEquals("new-refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(86400L, response.expiresIn());
        assertNotNull(response.user());
        assertEquals(userId.toString(), response.user().id());
        assertEquals(user.getEmail().getValue(), response.user().email());
        assertEquals(user.getName(), response.user().name());
        assertEquals(tenantId.toString(), response.user().tenantId());
        assertTrue(response.user().roles().contains("ADMIN"));

        verify(jwtTokenProvider, times(1)).validateToken(refreshToken);
        verify(jwtTokenProvider, times(1)).getUserIdFromToken(refreshToken);
        verify(jwtTokenProvider, times(1)).getTenantIdFromToken(refreshToken);
        verify(userRepository, times(1)).findById(userId);
        verify(jwtTokenProvider, times(1)).generateAccessToken(any(), any(), any(), any());
        verify(jwtTokenProvider, times(1)).generateRefreshToken(any(), any());
    }

    @Test
    @DisplayName("Should throw exception for invalid refresh token")
    void shouldThrowExceptionForInvalidRefreshToken() {
        // Given
        when(jwtTokenProvider.validateToken(refreshToken))
            .thenThrow(new JwtTokenProvider.InvalidTokenException("Invalid token"));

        // When & Then
        RefreshTokenUseCase.InvalidTokenException exception = assertThrows(
            RefreshTokenUseCase.InvalidTokenException.class,
            () -> refreshTokenUseCase.execute(request)
        );

        assertEquals("Invalid refresh token", exception.getMessage());
        verify(userRepository, never()).findById(any());
        verify(jwtTokenProvider, never()).generateAccessToken(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should throw exception when user does not exist")
    void shouldThrowExceptionWhenUserDoesNotExist() {
        // Given
        when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(Map.of());
        when(jwtTokenProvider.getUserIdFromToken(refreshToken)).thenReturn(userId);
        when(jwtTokenProvider.getTenantIdFromToken(refreshToken)).thenReturn(tenantId);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        RefreshTokenUseCase.InvalidTokenException exception = assertThrows(
            RefreshTokenUseCase.InvalidTokenException.class,
            () -> refreshTokenUseCase.execute(request)
        );

        assertEquals("User not found", exception.getMessage());
        verify(jwtTokenProvider, never()).generateAccessToken(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should throw exception when user is inactive")
    void shouldThrowExceptionWhenUserIsInactive() {
        // Given
        user.deactivate();
        when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(Map.of());
        when(jwtTokenProvider.getUserIdFromToken(refreshToken)).thenReturn(userId);
        when(jwtTokenProvider.getTenantIdFromToken(refreshToken)).thenReturn(tenantId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // When & Then
        RefreshTokenUseCase.UserInactiveException exception = assertThrows(
            RefreshTokenUseCase.UserInactiveException.class,
            () -> refreshTokenUseCase.execute(request)
        );

        assertEquals("User is inactive", exception.getMessage());
        verify(jwtTokenProvider, never()).generateAccessToken(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should throw exception when tenant ID mismatch")
    void shouldThrowExceptionWhenTenantIdMismatch() {
        // Given
        UUID differentTenantId = UUID.randomUUID();
        when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(Map.of());
        when(jwtTokenProvider.getUserIdFromToken(refreshToken)).thenReturn(userId);
        when(jwtTokenProvider.getTenantIdFromToken(refreshToken)).thenReturn(differentTenantId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // When & Then
        RefreshTokenUseCase.InvalidTokenException exception = assertThrows(
            RefreshTokenUseCase.InvalidTokenException.class,
            () -> refreshTokenUseCase.execute(request)
        );

        assertEquals("Token tenant mismatch", exception.getMessage());
        verify(jwtTokenProvider, never()).generateAccessToken(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should return empty roles when user has no roles")
    void shouldReturnEmptyRolesWhenUserHasNoRoles() {
        // Given
        User userWithoutRoles = new User(
            tenantId,
            "John Doe",
            Email.of("john@acme.com"),
            Password.create("password123")
        );
        userWithoutRoles.setId(userId);

        when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(Map.of());
        when(jwtTokenProvider.getUserIdFromToken(refreshToken)).thenReturn(userId);
        when(jwtTokenProvider.getTenantIdFromToken(refreshToken)).thenReturn(tenantId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(userWithoutRoles));
        when(jwtTokenProvider.generateAccessToken(any(), any(), any(), any()))
            .thenReturn("new-access-token");
        when(jwtTokenProvider.generateRefreshToken(any(), any()))
            .thenReturn("new-refresh-token");

        // When
        AuthResponse response = refreshTokenUseCase.execute(request);

        // Then
        assertTrue(response.user().roles().isEmpty());
    }

    @Test
    @DisplayName("Should generate new access and refresh tokens")
    void shouldGenerateNewAccessAndRefreshTokens() {
        // Given
        when(jwtTokenProvider.validateToken(refreshToken)).thenReturn(Map.of());
        when(jwtTokenProvider.getUserIdFromToken(refreshToken)).thenReturn(userId);
        when(jwtTokenProvider.getTenantIdFromToken(refreshToken)).thenReturn(tenantId);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(jwtTokenProvider.generateAccessToken(any(), any(), any(), any()))
            .thenReturn("new-access-token");
        when(jwtTokenProvider.generateRefreshToken(any(), any()))
            .thenReturn("new-refresh-token");

        // When
        AuthResponse response = refreshTokenUseCase.execute(request);

        // Then
        assertEquals("new-access-token", response.accessToken());
        assertEquals("new-refresh-token", response.refreshToken());
        assertNotEquals(refreshToken, response.refreshToken());
    }
}

