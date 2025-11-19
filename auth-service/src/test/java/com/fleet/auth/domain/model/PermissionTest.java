package com.fleet.auth.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Permission Entity Tests")
class PermissionTest {

    @Test
    @DisplayName("Should create permission with name, resource and action")
    void shouldCreatePermissionWithNameResourceAndAction() {
        // Given
        String name = "MANAGE_USERS";
        String resource = "users";
        String action = "manage";

        // When
        Permission permission = new Permission(name, resource, action);

        // Then
        assertNotNull(permission);
        assertEquals(name, permission.getName());
        assertEquals(resource, permission.getResource());
        assertEquals(action, permission.getAction());
    }

    @Test
    @DisplayName("Should throw exception for null name")
    void shouldThrowExceptionForNullName() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Permission(null, "users", "manage")
        );
    }

    @Test
    @DisplayName("Should throw exception for blank name")
    void shouldThrowExceptionForBlankName() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Permission("   ", "users", "manage")
        );
    }

    @Test
    @DisplayName("Should throw exception for null resource")
    void shouldThrowExceptionForNullResource() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Permission("MANAGE_USERS", null, "manage")
        );
    }

    @Test
    @DisplayName("Should throw exception for blank resource")
    void shouldThrowExceptionForBlankResource() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Permission("MANAGE_USERS", "   ", "manage")
        );
    }

    @Test
    @DisplayName("Should throw exception for null action")
    void shouldThrowExceptionForNullAction() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Permission("MANAGE_USERS", "users", null)
        );
    }

    @Test
    @DisplayName("Should throw exception for blank action")
    void shouldThrowExceptionForBlankAction() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Permission("MANAGE_USERS", "users", "   ")
        );
    }

    @Test
    @DisplayName("Should trim name, resource and action")
    void shouldTrimNameResourceAndAction() {
        // Given
        String name = "  MANAGE_USERS  ";
        String resource = "  users  ";
        String action = "  manage  ";

        // When
        Permission permission = new Permission(name, resource, action);

        // Then
        assertEquals("MANAGE_USERS", permission.getName());
        assertEquals("users", permission.getResource());
        assertEquals("manage", permission.getAction());
    }

    @Test
    @DisplayName("Should set description")
    void shouldSetDescription() {
        // Given
        Permission permission = new Permission("MANAGE_USERS", "users", "manage");
        String description = "Manage users permission";

        // When
        permission.setDescription(description);

        // Then
        assertEquals(description, permission.getDescription());
    }

    @Test
    @DisplayName("Should be equal for same id and name")
    void shouldBeEqualForSameIdAndName() {
        // Given
        Long id = 1L;
        Permission permission1 = new Permission("MANAGE_USERS", "users", "manage");
        Permission permission2 = new Permission("MANAGE_USERS", "users", "manage");
        permission1.setId(id);
        permission2.setId(id);

        // When & Then
        assertEquals(permission1, permission2);
        assertEquals(permission1.hashCode(), permission2.hashCode());
    }

    @Test
    @DisplayName("Should not be equal for different id or name")
    void shouldNotBeEqualForDifferentIdOrName() {
        // Given
        Permission permission1 = new Permission("MANAGE_USERS", "users", "manage");
        Permission permission2 = new Permission("DELETE_USERS", "users", "delete");

        // When & Then
        assertNotEquals(permission1, permission2);
    }
}

