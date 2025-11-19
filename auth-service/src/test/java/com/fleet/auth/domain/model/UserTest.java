package com.fleet.auth.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Aggregate Root Tests")
class UserTest {

    @Test
    @DisplayName("Should create user with all required fields")
    void shouldCreateUserWithAllRequiredFields() {
        // Given
        UUID tenantId = UUID.randomUUID();
        String name = "John Doe";
        Email email = Email.of("john@example.com");
        Password password = Password.create("password123");

        // When
        User user = new User(tenantId, name, email, password);

        // Then
        assertNotNull(user);
        assertNotNull(user.getId());
        assertEquals(tenantId, user.getTenantId());
        assertEquals(name, user.getName());
        assertEquals(email, user.getEmail());
        assertEquals(password, user.getPassword());
        assertTrue(user.isActive());
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
        assertTrue(user.getRoles().isEmpty());
    }

    @Test
    @DisplayName("Should throw exception for null tenant ID")
    void shouldThrowExceptionForNullTenantId() {
        // Given
        Email email = Email.of("john@example.com");
        Password password = Password.create("password123");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new User(null, "John Doe", email, password)
        );
    }

    @Test
    @DisplayName("Should throw exception for null name")
    void shouldThrowExceptionForNullName() {
        // Given
        UUID tenantId = UUID.randomUUID();
        Email email = Email.of("john@example.com");
        Password password = Password.create("password123");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new User(tenantId, null, email, password)
        );
    }

    @Test
    @DisplayName("Should throw exception for blank name")
    void shouldThrowExceptionForBlankName() {
        // Given
        UUID tenantId = UUID.randomUUID();
        Email email = Email.of("john@example.com");
        Password password = Password.create("password123");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new User(tenantId, "   ", email, password)
        );
    }

    @Test
    @DisplayName("Should throw exception for null email")
    void shouldThrowExceptionForNullEmail() {
        // Given
        UUID tenantId = UUID.randomUUID();
        Password password = Password.create("password123");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new User(tenantId, "John Doe", null, password)
        );
    }

    @Test
    @DisplayName("Should throw exception for null password")
    void shouldThrowExceptionForNullPassword() {
        // Given
        UUID tenantId = UUID.randomUUID();
        Email email = Email.of("john@example.com");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new User(tenantId, "John Doe", email, null)
        );
    }

    @Test
    @DisplayName("Should trim name")
    void shouldTrimName() {
        // Given
        UUID tenantId = UUID.randomUUID();
        Email email = Email.of("john@example.com");
        Password password = Password.create("password123");

        // When
        User user = new User(tenantId, "  John Doe  ", email, password);

        // Then
        assertEquals("John Doe", user.getName());
    }

    @Test
    @DisplayName("Should assign role to user")
    void shouldAssignRoleToUser() {
        // Given
        User user = createTestUser();
        Role role = new Role("ADMIN", "Administrator");

        // When
        user.assignRole(role);

        // Then
        assertTrue(user.hasRole("ADMIN"));
        assertEquals(1, user.getRoles().size());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    @DisplayName("Should throw exception for null role on assign")
    void shouldThrowExceptionForNullRoleOnAssign() {
        // Given
        User user = createTestUser();

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            user.assignRole(null)
        );
    }

    @Test
    @DisplayName("Should remove role from user")
    void shouldRemoveRoleFromUser() {
        // Given
        User user = createTestUser();
        Role role = new Role("ADMIN", "Administrator");
        user.assignRole(role);
        assertTrue(user.hasRole("ADMIN"));

        // When
        user.removeRole(role);

        // Then
        assertFalse(user.hasRole("ADMIN"));
        assertEquals(0, user.getRoles().size());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    @DisplayName("Should check if user has role")
    void shouldCheckIfUserHasRole() {
        // Given
        User user = createTestUser();
        Role role = new Role("ADMIN", "Administrator");
        user.assignRole(role);

        // When & Then
        assertTrue(user.hasRole("ADMIN"));
        assertFalse(user.hasRole("USER"));
    }

    @Test
    @DisplayName("Should check if user has permission")
    void shouldCheckIfUserHasPermission() {
        // Given
        User user = createTestUser();
        Role role = new Role("ADMIN", "Administrator");
        Permission permission = new Permission("MANAGE_USERS", "users", "manage");
        role.addPermission(permission);
        user.assignRole(role);

        // When & Then
        assertTrue(user.hasPermission("MANAGE_USERS"));
        assertFalse(user.hasPermission("DELETE_USERS"));
    }

    @Test
    @DisplayName("Should change password")
    void shouldChangePassword() {
        // Given
        User user = createTestUser();
        Password newPassword = Password.create("newpassword123");

        // When
        user.changePassword(newPassword);

        // Then
        assertEquals(newPassword, user.getPassword());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    @DisplayName("Should throw exception for null password on change")
    void shouldThrowExceptionForNullPasswordOnChange() {
        // Given
        User user = createTestUser();

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            user.changePassword(null)
        );
    }

    @Test
    @DisplayName("Should verify password correctly")
    void shouldVerifyPasswordCorrectly() {
        // Given
        String plainPassword = "password123";
        User user = createTestUser();
        Password newPassword = Password.create(plainPassword);
        user.changePassword(newPassword);

        // When & Then
        assertTrue(user.verifyPassword(plainPassword));
        assertFalse(user.verifyPassword("wrongpassword"));
    }

    @Test
    @DisplayName("Should activate user")
    void shouldActivateUser() {
        // Given
        User user = createTestUser();
        user.deactivate();
        assertFalse(user.isActive());

        // When
        user.activate();

        // Then
        assertTrue(user.isActive());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    @DisplayName("Should deactivate user")
    void shouldDeactivateUser() {
        // Given
        User user = createTestUser();
        assertTrue(user.isActive());

        // When
        user.deactivate();

        // Then
        assertFalse(user.isActive());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    @DisplayName("Should record login")
    void shouldRecordLogin() {
        // Given
        User user = createTestUser();
        assertNull(user.getLastLoginAt());

        // When
        user.recordLogin();

        // Then
        assertNotNull(user.getLastLoginAt());
        assertNotNull(user.getUpdatedAt());
    }

    @Test
    @DisplayName("Should set user ID")
    void shouldSetUserId() {
        // Given
        User user = createTestUser();
        UUID newId = UUID.randomUUID();

        // When
        user.setId(newId);

        // Then
        assertEquals(newId, user.getId());
    }

    @Test
    @DisplayName("Should throw exception for null ID")
    void shouldThrowExceptionForNullId() {
        // Given
        User user = createTestUser();

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            user.setId(null)
        );
    }

    @Test
    @DisplayName("Should return immutable roles set")
    void shouldReturnImmutableRolesSet() {
        // Given
        User user = createTestUser();
        Role role = new Role("ADMIN", "Administrator");
        user.assignRole(role);

        // When
        var roles = user.getRoles();
        roles.add(new Role("USER", "User"));

        // Then
        assertEquals(1, user.getRoles().size());
    }

    @Test
    @DisplayName("Should be equal for same ID")
    void shouldBeEqualForSameId() {
        // Given
        UUID id = UUID.randomUUID();
        User user1 = createTestUser();
        User user2 = createTestUser();
        user1.setId(id);
        user2.setId(id);

        // When & Then
        assertEquals(user1, user2);
        assertEquals(user1.hashCode(), user2.hashCode());
    }

    private User createTestUser() {
        return new User(
            UUID.randomUUID(),
            "John Doe",
            Email.of("john@example.com"),
            Password.create("password123")
        );
    }
}

