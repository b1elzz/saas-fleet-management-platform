package com.fleet.auth.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Email Value Object Tests")
class EmailTest {

    @Test
    @DisplayName("Should create valid email")
    void shouldCreateValidEmail() {
        // Given
        String validEmail = "user@example.com";

        // When
        Email email = Email.of(validEmail);

        // Then
        assertNotNull(email);
        assertEquals("user@example.com", email.getValue());
    }

    @Test
    @DisplayName("Should normalize email to lowercase")
    void shouldNormalizeEmailToLowercase() {
        // Given
        String emailWithCaps = "USER@EXAMPLE.COM";

        // When
        Email email = Email.of(emailWithCaps);

        // Then
        assertEquals("user@example.com", email.getValue());
    }

    @Test
    @DisplayName("Should trim email whitespace")
    void shouldTrimEmailWhitespace() {
        // Given
        String emailWithSpaces = "  user@example.com  ";

        // When
        Email email = Email.of(emailWithSpaces);

        // Then
        assertEquals("user@example.com", email.getValue());
    }

    @Test
    @DisplayName("Should throw exception for null email")
    void shouldThrowExceptionForNullEmail() {
        // Given & When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> Email.of(null)
        );

        assertEquals("Email cannot be null or blank", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception for blank email")
    void shouldThrowExceptionForBlankEmail() {
        // Given & When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> Email.of("   ")
        );

        assertEquals("Email cannot be null or blank", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception for invalid email format")
    void shouldThrowExceptionForInvalidEmailFormat() {
        // Given
        String invalidEmail = "invalid-email";

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> Email.of(invalidEmail)
        );

        assertTrue(exception.getMessage().contains("Invalid email format"));
    }

    @Test
    @DisplayName("Should accept valid email formats")
    void shouldAcceptValidEmailFormats() {
        // Given & When & Then
        assertDoesNotThrow(() -> Email.of("user@example.com"));
        assertDoesNotThrow(() -> Email.of("user.name@example.com"));
        assertDoesNotThrow(() -> Email.of("user+tag@example.co.uk"));
        assertDoesNotThrow(() -> Email.of("user_name@example-domain.com"));
    }

    @Test
    @DisplayName("Should reject invalid email formats")
    void shouldRejectInvalidEmailFormats() {
        // Given & When & Then
        assertThrows(IllegalArgumentException.class, () -> Email.of("@example.com"));
        assertThrows(IllegalArgumentException.class, () -> Email.of("user@"));
        assertThrows(IllegalArgumentException.class, () -> Email.of("user.example.com"));
        assertThrows(IllegalArgumentException.class, () -> Email.of("user @example.com"));
    }

    @Test
    @DisplayName("Should be equal for same email value")
    void shouldBeEqualForSameEmailValue() {
        // Given
        Email email1 = Email.of("user@example.com");
        Email email2 = Email.of("USER@EXAMPLE.COM");

        // When & Then
        assertEquals(email1, email2);
        assertEquals(email1.hashCode(), email2.hashCode());
    }

    @Test
    @DisplayName("Should not be equal for different email values")
    void shouldNotBeEqualForDifferentEmailValues() {
        // Given
        Email email1 = Email.of("user1@example.com");
        Email email2 = Email.of("user2@example.com");

        // When & Then
        assertNotEquals(email1, email2);
    }

    @Test
    @DisplayName("Should return email value as string")
    void shouldReturnEmailValueAsString() {
        // Given
        Email email = Email.of("user@example.com");

        // When
        String stringValue = email.toString();

        // Then
        assertEquals("user@example.com", stringValue);
    }
}

