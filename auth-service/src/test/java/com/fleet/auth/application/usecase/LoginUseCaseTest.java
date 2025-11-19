package com.fleet.auth.application.usecase;

import com.fleet.auth.application.dto.AuthResponse;
import com.fleet.auth.application.dto.LoginRequest;
import com.fleet.auth.domain.model.Email;
import com.fleet.auth.domain.model.Password;
import com.fleet.auth.domain.model.Role;
import com.fleet.auth.domain.model.Tenant;
import com.fleet.auth.domain.model.User;
import com.fleet.auth.domain.repository.TenantRepository;
import com.fleet.auth.domain.repository.UserRepository;
import com.fleet.auth.domain.service.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginUseCase Tests")
class LoginUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private LoginUseCase loginUseCase;

    private LoginRequest request;
    private Tenant tenant;
    private User user;
    private Role adminRole;

    @BeforeEach
    void setUp() {
        UUID tenantId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        tenant = new Tenant(
            "Acme Corp",
            "Acme Corporation",
            Email.of("contact@acme.com"),
            "12345678901"
        );
        tenant.setId(tenantId);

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

        request = new LoginRequest(
            "john@acme.com",
            "password123",
            tenantId.toString()
        );
    }

    @Test
    @DisplayName("Should login successfully with valid credentials")
    void shouldLoginSuccessfullyWithValidCredentials() {
        // Given
        when(tenantRepository.findById(any(UUID.class))).thenReturn(Optional.of(tenant));
        when(userRepository.findByEmailAndTenantId(anyString(), any(UUID.class)))
            .thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtTokenProvider.generateAccessToken(any(), any(), any(), any()))
            .thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(any(), any()))
            .thenReturn("refresh-token");

        // When
        AuthResponse response = loginUseCase.execute(request);

        // Then
        assertNotNull(response);
        assertEquals("access-token", response.accessToken());
        assertEquals("refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(86400L, response.expiresIn());
        assertNotNull(response.user());
        assertEquals(user.getId().toString(), response.user().id());
        assertEquals(request.email(), response.user().email());
        assertEquals(user.getName(), response.user().name());
        assertEquals(tenant.getId().toString(), response.user().tenantId());
        assertTrue(response.user().roles().contains("ADMIN"));

        verify(tenantRepository, times(1)).findById(any(UUID.class));
        verify(userRepository, times(1)).findByEmailAndTenantId(anyString(), any(UUID.class));
        verify(userRepository, times(1)).save(any(User.class));
        verify(jwtTokenProvider, times(1)).generateAccessToken(any(), any(), any(), any());
        verify(jwtTokenProvider, times(1)).generateRefreshToken(any(), any());
    }

    @Test
    @DisplayName("Should throw exception for invalid tenant ID format")
    void shouldThrowExceptionForInvalidTenantIdFormat() {
        // Given
        LoginRequest invalidRequest = new LoginRequest(
            "john@acme.com",
            "password123",
            "invalid-uuid"
        );

        // When & Then
        LoginUseCase.InvalidCredentialsException exception = assertThrows(
            LoginUseCase.InvalidCredentialsException.class,
            () -> loginUseCase.execute(invalidRequest)
        );

        assertEquals("Invalid tenant ID", exception.getMessage());
        verify(tenantRepository, never()).findById(any());
        verify(userRepository, never()).findByEmailAndTenantId(anyString(), any(UUID.class));
    }

    @Test
    @DisplayName("Should throw exception when tenant does not exist")
    void shouldThrowExceptionWhenTenantDoesNotExist() {
        // Given
        when(tenantRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        // When & Then
        LoginUseCase.InvalidCredentialsException exception = assertThrows(
            LoginUseCase.InvalidCredentialsException.class,
            () -> loginUseCase.execute(request)
        );

        assertEquals("Invalid tenant", exception.getMessage());
        verify(userRepository, never()).findByEmailAndTenantId(anyString(), any(UUID.class));
    }

    @Test
    @DisplayName("Should throw exception when tenant is inactive")
    void shouldThrowExceptionWhenTenantIsInactive() {
        // Given
        tenant.deactivate();
        when(tenantRepository.findById(any(UUID.class))).thenReturn(Optional.of(tenant));

        // When & Then
        LoginUseCase.TenantInactiveException exception = assertThrows(
            LoginUseCase.TenantInactiveException.class,
            () -> loginUseCase.execute(request)
        );

        assertEquals("Tenant is inactive", exception.getMessage());
        verify(userRepository, never()).findByEmailAndTenantId(anyString(), any(UUID.class));
    }

    @Test
    @DisplayName("Should throw exception when user does not exist")
    void shouldThrowExceptionWhenUserDoesNotExist() {
        // Given
        when(tenantRepository.findById(any(UUID.class))).thenReturn(Optional.of(tenant));
        when(userRepository.findByEmailAndTenantId(anyString(), any(UUID.class)))
            .thenReturn(Optional.empty());

        // When & Then
        LoginUseCase.InvalidCredentialsException exception = assertThrows(
            LoginUseCase.InvalidCredentialsException.class,
            () -> loginUseCase.execute(request)
        );

        assertEquals("Invalid credentials", exception.getMessage());
        verify(jwtTokenProvider, never()).generateAccessToken(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should throw exception when user is inactive")
    void shouldThrowExceptionWhenUserIsInactive() {
        // Given
        user.deactivate();
        when(tenantRepository.findById(any(UUID.class))).thenReturn(Optional.of(tenant));
        when(userRepository.findByEmailAndTenantId(anyString(), any(UUID.class)))
            .thenReturn(Optional.of(user));

        // When & Then
        LoginUseCase.UserInactiveException exception = assertThrows(
            LoginUseCase.UserInactiveException.class,
            () -> loginUseCase.execute(request)
        );

        assertEquals("User is inactive", exception.getMessage());
        verify(jwtTokenProvider, never()).generateAccessToken(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should throw exception for invalid password")
    void shouldThrowExceptionForInvalidPassword() {
        // Given
        LoginRequest wrongPasswordRequest = new LoginRequest(
            "john@acme.com",
            "wrongpassword",
            tenant.getId().toString()
        );
        when(tenantRepository.findById(any(UUID.class))).thenReturn(Optional.of(tenant));
        when(userRepository.findByEmailAndTenantId(anyString(), any(UUID.class)))
            .thenReturn(Optional.of(user));

        // When & Then
        LoginUseCase.InvalidCredentialsException exception = assertThrows(
            LoginUseCase.InvalidCredentialsException.class,
            () -> loginUseCase.execute(wrongPasswordRequest)
        );

        assertEquals("Invalid credentials", exception.getMessage());
        verify(jwtTokenProvider, never()).generateAccessToken(any(), any(), any(), any());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should record login timestamp")
    void shouldRecordLoginTimestamp() {
        // Given
        when(tenantRepository.findById(any(UUID.class))).thenReturn(Optional.of(tenant));
        when(userRepository.findByEmailAndTenantId(anyString(), any(UUID.class)))
            .thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(jwtTokenProvider.generateAccessToken(any(), any(), any(), any()))
            .thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(any(), any()))
            .thenReturn("refresh-token");

        // When
        loginUseCase.execute(request);

        // Then
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should return empty roles when user has no roles")
    void shouldReturnEmptyRolesWhenUserHasNoRoles() {
        // Given
        User userWithoutRoles = new User(
            tenant.getId(),
            "John Doe",
            Email.of("john@acme.com"),
            Password.create("password123")
        );
        userWithoutRoles.setId(user.getId());

        when(tenantRepository.findById(any(UUID.class))).thenReturn(Optional.of(tenant));
        when(userRepository.findByEmailAndTenantId(anyString(), any(UUID.class)))
            .thenReturn(Optional.of(userWithoutRoles));
        when(userRepository.save(any(User.class))).thenReturn(userWithoutRoles);
        when(jwtTokenProvider.generateAccessToken(any(), any(), any(), any()))
            .thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(any(), any()))
            .thenReturn("refresh-token");

        // When
        AuthResponse response = loginUseCase.execute(request);

        // Then
        assertTrue(response.user().roles().isEmpty());
    }
}

