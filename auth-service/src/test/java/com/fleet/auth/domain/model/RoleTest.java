package com.fleet.auth.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Role Entity Tests")
class RoleTest {

    @Test
    @DisplayName("Should create role with name and description")
    void shouldCreateRoleWithNameAndDescription() {
        // Given
        String name = "ADMIN";
        String description = "Administrator role";

        // When
        Role role = new Role(name, description);

        // Then
        assertNotNull(role);
        assertEquals(name, role.getName());
        assertEquals(description, role.getDescription());
        assertTrue(role.getPermissions().isEmpty());
    }

    @Test
    @DisplayName("Should throw exception for null name")
    void shouldThrowExceptionForNullName() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Role(null, "Description")
        );
    }

    @Test
    @DisplayName("Should throw exception for blank name")
    void shouldThrowExceptionForBlankName() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Role("   ", "Description")
        );
    }

    @Test
    @DisplayName("Should trim name")
    void shouldTrimName() {
        // Given
        String name = "  ADMIN  ";

        // When
        Role role = new Role(name, "Description");

        // Then
        assertEquals("ADMIN", role.getName());
    }

    @Test
    @DisplayName("Should add permission to role")
    void shouldAddPermissionToRole() {
        // Given
        Role role = new Role("ADMIN", "Administrator");
        Permission permission = new Permission("MANAGE_USERS", "users", "manage");

        // When
        role.addPermission(permission);

        // Then
        assertTrue(role.hasPermission("MANAGE_USERS"));
        assertEquals(1, role.getPermissions().size());
    }

    @Test
    @DisplayName("Should throw exception for null permission on add")
    void shouldThrowExceptionForNullPermissionOnAdd() {
        // Given
        Role role = new Role("ADMIN", "Administrator");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            role.addPermission(null)
        );
    }

    @Test
    @DisplayName("Should remove permission from role")
    void shouldRemovePermissionFromRole() {
        // Given
        Role role = new Role("ADMIN", "Administrator");
        Permission permission = new Permission("MANAGE_USERS", "users", "manage");
        role.addPermission(permission);
        assertTrue(role.hasPermission("MANAGE_USERS"));

        // When
        role.removePermission(permission);

        // Then
        assertFalse(role.hasPermission("MANAGE_USERS"));
        assertEquals(0, role.getPermissions().size());
    }

    @Test
    @DisplayName("Should check if role has permission")
    void shouldCheckIfRoleHasPermission() {
        // Given
        Role role = new Role("ADMIN", "Administrator");
        Permission permission = new Permission("MANAGE_USERS", "users", "manage");
        role.addPermission(permission);

        // When & Then
        assertTrue(role.hasPermission("MANAGE_USERS"));
        assertFalse(role.hasPermission("DELETE_USERS"));
    }

    @Test
    @DisplayName("Should return immutable permissions set")
    void shouldReturnImmutablePermissionsSet() {
        // Given
        Role role = new Role("ADMIN", "Administrator");
        Permission permission = new Permission("MANAGE_USERS", "users", "manage");
        role.addPermission(permission);

        // When
        var permissions = role.getPermissions();
        permissions.add(new Permission("DELETE_USERS", "users", "delete"));

        // Then
        assertEquals(1, role.getPermissions().size());
    }

    @Test
    @DisplayName("Should be equal for same id and name")
    void shouldBeEqualForSameIdAndName() {
        // Given
        Long id = 1L;
        Role role1 = new Role("ADMIN", "Administrator");
        Role role2 = new Role("ADMIN", "Administrator");
        role1.setId(id);
        role2.setId(id);

        // When & Then
        assertEquals(role1, role2);
        assertEquals(role1.hashCode(), role2.hashCode());
    }

    @Test
    @DisplayName("Should not be equal for different id or name")
    void shouldNotBeEqualForDifferentIdOrName() {
        // Given
        Role role1 = new Role("ADMIN", "Administrator");
        Role role2 = new Role("USER", "User");

        // When & Then
        assertNotEquals(role1, role2);
    }
}

