package com.fleet.auth.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tenant Aggregate Root Tests")
class TenantTest {

    @Test
    @DisplayName("Should create tenant with all required fields")
    void shouldCreateTenantWithAllRequiredFields() {
        // Given
        String name = "Acme Corp";
        String companyName = "Acme Corporation";
        Email contactEmail = Email.of("contact@acme.com");
        String documentNumber = "12345678901";

        // When
        Tenant tenant = new Tenant(name, companyName, contactEmail, documentNumber);

        // Then
        assertNotNull(tenant);
        assertNotNull(tenant.getId());
        assertEquals(name, tenant.getName());
        assertEquals(companyName, tenant.getCompanyName());
        assertEquals(contactEmail, tenant.getContactEmail());
        assertEquals(documentNumber, tenant.getDocumentNumber());
        assertTrue(tenant.isActive());
        assertNotNull(tenant.getCreatedAt());
        assertNotNull(tenant.getUpdatedAt());
    }

    @Test
    @DisplayName("Should throw exception for null name")
    void shouldThrowExceptionForNullName() {
        // Given
        Email contactEmail = Email.of("contact@acme.com");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Tenant(null, "Company", contactEmail, "12345678901")
        );
    }

    @Test
    @DisplayName("Should throw exception for blank name")
    void shouldThrowExceptionForBlankName() {
        // Given
        Email contactEmail = Email.of("contact@acme.com");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Tenant("   ", "Company", contactEmail, "12345678901")
        );
    }

    @Test
    @DisplayName("Should throw exception for null company name")
    void shouldThrowExceptionForNullCompanyName() {
        // Given
        Email contactEmail = Email.of("contact@acme.com");

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Tenant("Name", null, contactEmail, "12345678901")
        );
    }

    @Test
    @DisplayName("Should throw exception for null contact email")
    void shouldThrowExceptionForNullContactEmail() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            new Tenant("Name", "Company", null, "12345678901")
        );
    }

    @Test
    @DisplayName("Should trim name and company name")
    void shouldTrimNameAndCompanyName() {
        // Given
        String name = "  Acme Corp  ";
        String companyName = "  Acme Corporation  ";
        Email contactEmail = Email.of("contact@acme.com");

        // When
        Tenant tenant = new Tenant(name, companyName, contactEmail, "12345678901");

        // Then
        assertEquals("Acme Corp", tenant.getName());
        assertEquals("Acme Corporation", tenant.getCompanyName());
    }

    @Test
    @DisplayName("Should activate tenant")
    void shouldActivateTenant() {
        // Given
        Tenant tenant = createTestTenant();
        tenant.deactivate();
        assertFalse(tenant.isActive());

        // When
        tenant.activate();

        // Then
        assertTrue(tenant.isActive());
        assertNotNull(tenant.getUpdatedAt());
    }

    @Test
    @DisplayName("Should deactivate tenant")
    void shouldDeactivateTenant() {
        // Given
        Tenant tenant = createTestTenant();
        assertTrue(tenant.isActive());

        // When
        tenant.deactivate();

        // Then
        assertFalse(tenant.isActive());
        assertNotNull(tenant.getUpdatedAt());
    }

    @Test
    @DisplayName("Should update contact email")
    void shouldUpdateContactEmail() {
        // Given
        Tenant tenant = createTestTenant();
        Email newEmail = Email.of("newcontact@acme.com");

        // When
        tenant.updateContactEmail(newEmail);

        // Then
        assertEquals(newEmail, tenant.getContactEmail());
        assertNotNull(tenant.getUpdatedAt());
    }

    @Test
    @DisplayName("Should throw exception for null email on update")
    void shouldThrowExceptionForNullEmailOnUpdate() {
        // Given
        Tenant tenant = createTestTenant();

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            tenant.updateContactEmail(null)
        );
    }

    @Test
    @DisplayName("Should set tenant ID")
    void shouldSetTenantId() {
        // Given
        Tenant tenant = createTestTenant();
        UUID newId = UUID.randomUUID();

        // When
        tenant.setId(newId);

        // Then
        assertEquals(newId, tenant.getId());
    }

    @Test
    @DisplayName("Should throw exception for null ID")
    void shouldThrowExceptionForNullId() {
        // Given
        Tenant tenant = createTestTenant();

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
            tenant.setId(null)
        );
    }

    @Test
    @DisplayName("Should be equal for same ID")
    void shouldBeEqualForSameId() {
        // Given
        UUID id = UUID.randomUUID();
        Tenant tenant1 = createTestTenant();
        Tenant tenant2 = createTestTenant();
        tenant1.setId(id);
        tenant2.setId(id);

        // When & Then
        assertEquals(tenant1, tenant2);
        assertEquals(tenant1.hashCode(), tenant2.hashCode());
    }

    @Test
    @DisplayName("Should not be equal for different IDs")
    void shouldNotBeEqualForDifferentIds() {
        // Given
        Tenant tenant1 = createTestTenant();
        Tenant tenant2 = createTestTenant();

        // When & Then
        assertNotEquals(tenant1, tenant2);
    }

    private Tenant createTestTenant() {
        return new Tenant(
            "Acme Corp",
            "Acme Corporation",
            Email.of("contact@acme.com"),
            "12345678901"
        );
    }
}

