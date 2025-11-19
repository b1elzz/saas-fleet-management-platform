package com.fleet.auth.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Password Value Object Tests")
class PasswordTest {

    @Test
    @DisplayName("Should create password with hash and salt")
    void shouldCreatePasswordWithHashAndSalt() {
        // Given
        String plainPassword = "password123";

        // When
        Password password = Password.create(plainPassword);

        // Then
        assertNotNull(password);
        assertNotNull(password.getHashedValue());
        assertNotNull(password.getSalt());
        assertFalse(password.getHashedValue().isEmpty());
        assertFalse(password.getSalt().isEmpty());
    }

    @Test
    @DisplayName("Should not store plain password")
    void shouldNotStorePlainPassword() {
        // Given
        String plainPassword = "password123";

        // When
        Password password = Password.create(plainPassword);

        // Then
        assertNotEquals(plainPassword, password.getHashedValue());
        assertNotEquals(plainPassword, password.getSalt());
    }

    @Test
    @DisplayName("Should generate different salt for same password")
    void shouldGenerateDifferentSaltForSamePassword() {
        // Given
        String plainPassword = "password123";

        // When
        Password password1 = Password.create(plainPassword);
        Password password2 = Password.create(plainPassword);

        // Then
        assertNotEquals(password1.getSalt(), password2.getSalt());
        assertNotEquals(password1.getHashedValue(), password2.getHashedValue());
    }

    @Test
    @DisplayName("Should match correct plain password")
    void shouldMatchCorrectPlainPassword() {
        // Given
        String plainPassword = "password123";
        Password password = Password.create(plainPassword);

        // When
        boolean matches = password.matches(plainPassword);

        // Then
        assertTrue(matches);
    }

    @Test
    @DisplayName("Should not match incorrect plain password")
    void shouldNotMatchIncorrectPlainPassword() {
        // Given
        String plainPassword = "password123";
        String wrongPassword = "wrongpassword";
        Password password = Password.create(plainPassword);

        // When
        boolean matches = password.matches(wrongPassword);

        // Then
        assertFalse(matches);
    }

    @Test
    @DisplayName("Should throw exception for null password")
    void shouldThrowExceptionForNullPassword() {
        // Given & When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> Password.create(null)
        );

        assertEquals("Password cannot be null or blank", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception for blank password")
    void shouldThrowExceptionForBlankPassword() {
        // Given & When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> Password.create("   ")
        );

        assertEquals("Password cannot be null or blank", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception for password shorter than minimum length")
    void shouldThrowExceptionForPasswordShorterThanMinimumLength() {
        // Given
        String shortPassword = "short";

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> Password.create(shortPassword)
        );

        assertTrue(exception.getMessage().contains("must be at least"));
    }

    @Test
    @DisplayName("Should accept password with minimum length")
    void shouldAcceptPasswordWithMinimumLength() {
        // Given
        String minLengthPassword = "12345678";

        // When & Then
        assertDoesNotThrow(() -> Password.create(minLengthPassword));
    }

    @Test
    @DisplayName("Should create password from hashed value and salt")
    void shouldCreatePasswordFromHashedValueAndSalt() {
        // Given
        String hashedValue = "hashed123";
        String salt = "salt123";

        // When
        Password password = Password.fromHashed(hashedValue, salt);

        // Then
        assertNotNull(password);
        assertEquals(hashedValue, password.getHashedValue());
        assertEquals(salt, password.getSalt());
    }

    @Test
    @DisplayName("Should throw exception for null hashed value")
    void shouldThrowExceptionForNullHashedValue() {
        // Given & When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> Password.fromHashed(null, "salt")
        );

        assertEquals("Hashed password cannot be null or blank", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception for null salt")
    void shouldThrowExceptionForNullSalt() {
        // Given & When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> Password.fromHashed("hashed", null)
        );

        assertEquals("Salt cannot be null or blank", exception.getMessage());
    }

    @Test
    @DisplayName("Should be equal for same hash and salt")
    void shouldBeEqualForSameHashAndSalt() {
        // Given
        String hashedValue = "hashed123";
        String salt = "salt123";
        Password password1 = Password.fromHashed(hashedValue, salt);
        Password password2 = Password.fromHashed(hashedValue, salt);

        // When & Then
        assertEquals(password1, password2);
        assertEquals(password1.hashCode(), password2.hashCode());
    }

    @Test
    @DisplayName("Should not be equal for different hash or salt")
    void shouldNotBeEqualForDifferentHashOrSalt() {
        // Given
        Password password1 = Password.fromHashed("hashed1", "salt1");
        Password password2 = Password.fromHashed("hashed2", "salt1");
        Password password3 = Password.fromHashed("hashed1", "salt2");

        // When & Then
        assertNotEquals(password1, password2);
        assertNotEquals(password1, password3);
    }

    @Test
    @DisplayName("Should return masked string representation")
    void shouldReturnMaskedStringRepresentation() {
        // Given
        Password password = Password.create("password123");

        // When
        String stringValue = password.toString();

        // Then
        assertEquals("Password{hashed}", stringValue);
        assertFalse(stringValue.contains("password123"));
    }
}

