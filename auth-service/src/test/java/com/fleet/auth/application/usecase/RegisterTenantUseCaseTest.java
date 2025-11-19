package com.fleet.auth.application.usecase;

import com.fleet.auth.application.dto.AuthResponse;
import com.fleet.auth.application.dto.RegisterTenantRequest;
import com.fleet.auth.domain.model.Email;
import com.fleet.auth.domain.model.Password;
import com.fleet.auth.domain.model.Role;
import com.fleet.auth.domain.model.Tenant;
import com.fleet.auth.domain.model.User;
import com.fleet.auth.domain.repository.RoleRepository;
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
@DisplayName("RegisterTenantUseCase Tests")
class RegisterTenantUseCaseTest {

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private RegisterTenantUseCase registerTenantUseCase;

    private RegisterTenantRequest request;
    private Tenant savedTenant;
    private User savedUser;
    private Role adminRole;

    @BeforeEach
    void setUp() {
        request = new RegisterTenantRequest(
            "Acme Corp",
            "Acme Corporation",
            "contact@acme.com",
            "12345678901",
            "John Doe",
            "john@acme.com",
            "password123"
        );

        UUID tenantId = UUID.randomUUID();
        savedTenant = new Tenant(
            request.name(),
            request.companyName(),
            Email.of(request.contactEmail()),
            request.documentNumber()
        );
        savedTenant.setId(tenantId);

        UUID userId = UUID.randomUUID();
        savedUser = new User(
            tenantId,
            request.adminName(),
            Email.of(request.adminEmail()),
            Password.create(request.password())
        );
        savedUser.setId(userId);

        adminRole = new Role("ADMIN", "Administrator");
        adminRole.setId(1L);
        savedUser.assignRole(adminRole);
    }

    @Test
    @DisplayName("Should register tenant and admin user successfully")
    void shouldRegisterTenantAndAdminUserSuccessfully() {
        // Given
        when(tenantRepository.existsByDocumentNumber(request.documentNumber())).thenReturn(false);
        when(tenantRepository.existsByContactEmail(request.contactEmail())).thenReturn(false);
        when(userRepository.existsByEmail(request.adminEmail())).thenReturn(false);
        when(tenantRepository.save(any(Tenant.class))).thenReturn(savedTenant);
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(adminRole));
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtTokenProvider.generateAccessToken(any(), any(), any(), any())).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(any(), any())).thenReturn("refresh-token");

        // When
        AuthResponse response = registerTenantUseCase.execute(request);

        // Then
        assertNotNull(response);
        assertEquals("access-token", response.accessToken());
        assertEquals("refresh-token", response.refreshToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(86400L, response.expiresIn());
        assertNotNull(response.user());
        assertEquals(savedUser.getId().toString(), response.user().id());
        assertEquals(request.adminEmail(), response.user().email());
        assertEquals(request.adminName(), response.user().name());
        assertEquals(savedTenant.getId().toString(), response.user().tenantId());
        assertTrue(response.user().roles().contains("ADMIN"));

        verify(tenantRepository, times(1)).existsByDocumentNumber(request.documentNumber());
        verify(tenantRepository, times(1)).existsByContactEmail(request.contactEmail());
        verify(userRepository, times(1)).existsByEmail(request.adminEmail());
        verify(tenantRepository, times(1)).save(any(Tenant.class));
        verify(roleRepository, times(1)).findByName("ADMIN");
        verify(userRepository, times(1)).save(any(User.class));
        verify(jwtTokenProvider, times(1)).generateAccessToken(any(), any(), any(), any());
        verify(jwtTokenProvider, times(1)).generateRefreshToken(any(), any());
    }

    @Test
    @DisplayName("Should throw exception when tenant document already exists")
    void shouldThrowExceptionWhenTenantDocumentAlreadyExists() {
        // Given
        when(tenantRepository.existsByDocumentNumber(request.documentNumber())).thenReturn(true);

        // When & Then
        RegisterTenantUseCase.TenantAlreadyExistsException exception = assertThrows(
            RegisterTenantUseCase.TenantAlreadyExistsException.class,
            () -> registerTenantUseCase.execute(request)
        );

        assertTrue(exception.getMessage().contains(request.documentNumber()));
        verify(tenantRepository, never()).save(any(Tenant.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when tenant email already exists")
    void shouldThrowExceptionWhenTenantEmailAlreadyExists() {
        // Given
        when(tenantRepository.existsByDocumentNumber(request.documentNumber())).thenReturn(false);
        when(tenantRepository.existsByContactEmail(request.contactEmail())).thenReturn(true);

        // When & Then
        RegisterTenantUseCase.TenantAlreadyExistsException exception = assertThrows(
            RegisterTenantUseCase.TenantAlreadyExistsException.class,
            () -> registerTenantUseCase.execute(request)
        );

        assertTrue(exception.getMessage().contains(request.contactEmail()));
        verify(tenantRepository, never()).save(any(Tenant.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw exception when user email already exists")
    void shouldThrowExceptionWhenUserEmailAlreadyExists() {
        // Given
        when(tenantRepository.existsByDocumentNumber(request.documentNumber())).thenReturn(false);
        when(tenantRepository.existsByContactEmail(request.contactEmail())).thenReturn(false);
        when(userRepository.existsByEmail(request.adminEmail())).thenReturn(true);

        // When & Then
        RegisterTenantUseCase.UserAlreadyExistsException exception = assertThrows(
            RegisterTenantUseCase.UserAlreadyExistsException.class,
            () -> registerTenantUseCase.execute(request)
        );

        assertTrue(exception.getMessage().contains(request.adminEmail()));
        verify(tenantRepository, never()).save(any(Tenant.class));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should register tenant even when ADMIN role does not exist")
    void shouldRegisterTenantEvenWhenAdminRoleDoesNotExist() {
        // Given
        User userWithoutRole = new User(
            savedTenant.getId(),
            request.adminName(),
            Email.of(request.adminEmail()),
            Password.create(request.password())
        );
        userWithoutRole.setId(savedUser.getId());

        when(tenantRepository.existsByDocumentNumber(request.documentNumber())).thenReturn(false);
        when(tenantRepository.existsByContactEmail(request.contactEmail())).thenReturn(false);
        when(userRepository.existsByEmail(request.adminEmail())).thenReturn(false);
        when(tenantRepository.save(any(Tenant.class))).thenReturn(savedTenant);
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(userWithoutRole);
        when(jwtTokenProvider.generateAccessToken(any(), any(), any(), any())).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(any(), any())).thenReturn("refresh-token");

        // When
        AuthResponse response = registerTenantUseCase.execute(request);

        // Then
        assertNotNull(response);
        assertTrue(response.user().roles().isEmpty());
        verify(roleRepository, times(1)).findByName("ADMIN");
    }

    @Test
    @DisplayName("Should assign ADMIN role when it exists")
    void shouldAssignAdminRoleWhenItExists() {
        // Given
        when(tenantRepository.existsByDocumentNumber(request.documentNumber())).thenReturn(false);
        when(tenantRepository.existsByContactEmail(request.contactEmail())).thenReturn(false);
        when(userRepository.existsByEmail(request.adminEmail())).thenReturn(false);
        when(tenantRepository.save(any(Tenant.class))).thenReturn(savedTenant);
        when(roleRepository.findByName("ADMIN")).thenReturn(Optional.of(adminRole));
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtTokenProvider.generateAccessToken(any(), any(), any(), any())).thenReturn("access-token");
        when(jwtTokenProvider.generateRefreshToken(any(), any())).thenReturn("refresh-token");

        // When
        AuthResponse response = registerTenantUseCase.execute(request);

        // Then
        assertTrue(response.user().roles().contains("ADMIN"));
        verify(roleRepository, times(1)).findByName("ADMIN");
    }
}

