package com.fleet.auth.application.usecase;

import com.fleet.auth.application.dto.RegisterTenantRequest;
import com.fleet.auth.application.dto.AuthResponse;
import com.fleet.auth.domain.model.Email;
import com.fleet.auth.domain.model.Password;
import com.fleet.auth.domain.model.Role;
import com.fleet.auth.domain.model.Tenant;
import com.fleet.auth.domain.model.User;
import com.fleet.auth.domain.event.TenantCreatedEvent;
import com.fleet.auth.domain.event.UserCreatedEvent;
import com.fleet.auth.domain.repository.RoleRepository;
import com.fleet.auth.domain.repository.TenantRepository;
import com.fleet.auth.domain.repository.UserRepository;
import com.fleet.auth.domain.service.DomainEventPublisher;
import com.fleet.auth.domain.service.JwtTokenProvider;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Use case for tenant registration.
 * Creates a new tenant and an admin user.
 */
public class RegisterTenantUseCase {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final DomainEventPublisher eventPublisher;

    public RegisterTenantUseCase(
            TenantRepository tenantRepository,
            UserRepository userRepository,
            RoleRepository roleRepository,
            JwtTokenProvider jwtTokenProvider,
            DomainEventPublisher eventPublisher) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.eventPublisher = eventPublisher;
    }

    public AuthResponse execute(RegisterTenantRequest request) {
        // Validate tenant doesn't exist
        if (tenantRepository.existsByDocumentNumber(request.documentNumber())) {
            throw new TenantAlreadyExistsException("Tenant with document " + request.documentNumber() + " already exists");
        }

        if (tenantRepository.existsByContactEmail(request.contactEmail())) {
            throw new TenantAlreadyExistsException("Tenant with email " + request.contactEmail() + " already exists");
        }

        // Validate user doesn't exist
        if (userRepository.existsByEmail(request.adminEmail())) {
            throw new UserAlreadyExistsException("User with email " + request.adminEmail() + " already exists");
        }

        // Create tenant
        Email tenantEmail = Email.of(request.contactEmail());
        Tenant tenant = new Tenant(
                request.name(),
                request.companyName(),
                tenantEmail,
                request.documentNumber()
        );
        tenant = tenantRepository.save(tenant);

        // Publish tenant created event
        eventPublisher.publish(TenantCreatedEvent.of(
            tenant.getId(),
            tenant.getName(),
            tenant.getCompanyName(),
            tenant.getContactEmail().getValue(),
            tenant.getDocumentNumber(),
            tenant.getCreatedAt()
        ));

        // Create admin user
        Email userEmail = Email.of(request.adminEmail());
        Password password = Password.create(request.password());
        User adminUser = new User(
                tenant.getId(),
                request.adminName(),
                userEmail,
                password
        );

        // Assign default ADMIN role
        Optional<Role> adminRole = roleRepository.findByName("ADMIN");
        if (adminRole.isPresent()) {
            adminUser.assignRole(adminRole.get());
        }

        adminUser = userRepository.save(adminUser);

        // Publish user created event
        eventPublisher.publish(UserCreatedEvent.of(
            adminUser.getId(),
            adminUser.getTenantId(),
            adminUser.getEmail().getValue(),
            adminUser.getName(),
            adminUser.getCreatedAt()
        ));

        // Generate tokens
        Set<String> roles = adminUser.getRoles().stream()
                .map(Role::getName)
                .collect(java.util.stream.Collectors.toSet());
        String accessToken = jwtTokenProvider.generateAccessToken(
                adminUser.getId(),
                tenant.getId(),
                adminUser.getEmail().getValue(),
                roles
        );
        String refreshToken = jwtTokenProvider.generateRefreshToken(
                adminUser.getId(),
                tenant.getId()
        );

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                86400L, // 24 hours
                new AuthResponse.UserInfo(
                        adminUser.getId().toString(),
                        adminUser.getEmail().getValue(),
                        adminUser.getName(),
                        tenant.getId().toString(),
                        roles
                )
        );
    }

    public static class TenantAlreadyExistsException extends RuntimeException {
        public TenantAlreadyExistsException(String message) {
            super(message);
        }
    }

    public static class UserAlreadyExistsException extends RuntimeException {
        public UserAlreadyExistsException(String message) {
            super(message);
        }
    }
}

