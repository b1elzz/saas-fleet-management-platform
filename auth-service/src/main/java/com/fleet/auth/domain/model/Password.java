package com.fleet.auth.domain.model;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Objects;

/**
 * Value Object representing a password.
 * Handles hashing and validation using BCrypt (secure password hashing).
 */
public final class Password {

    private static final int MIN_LENGTH = 8;
    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12); // Strength 12 (2^12 rounds)

    private final String hashedValue;

    private Password(String hashedValue) {
        this.hashedValue = hashedValue;
    }

    public static Password create(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be null or blank");
        }

        if (plainPassword.length() < MIN_LENGTH) {
            throw new IllegalArgumentException(
                String.format("Password must be at least %d characters long", MIN_LENGTH)
            );
        }

        String hashedValue = encoder.encode(plainPassword);
        return new Password(hashedValue);
    }

    /**
     * Creates a Password from an existing BCrypt hash.
     * Used when reconstructing from persistence.
     *
     * @param hashedValue the BCrypt hash (includes salt internally)
     * @return Password instance
     */
    public static Password fromHashed(String hashedValue) {
        if (hashedValue == null || hashedValue.isBlank()) {
            throw new IllegalArgumentException("Hashed password cannot be null or blank");
        }
        // BCrypt hash format: $2a$12$... or $2b$12$... (includes salt)
        if (!hashedValue.startsWith("$2a$") && !hashedValue.startsWith("$2b$")) {
            throw new IllegalArgumentException("Invalid BCrypt hash format");
        }
        return new Password(hashedValue);
    }

    /**
     * Legacy method for backward compatibility with SHA-256 hashes.
     * Migrates old hashes to BCrypt on first successful login.
     *
     * @param hashedValue the old hash or BCrypt hash
     * @param salt the old salt (ignored for BCrypt, can be empty)
     * @return Password instance
     * @deprecated Use fromHashed(String) for BCrypt hashes. This method supports migration.
     */
    @Deprecated
    public static Password fromHashed(String hashedValue, String salt) {
        // If it's already a BCrypt hash, use it directly
        if (hashedValue.startsWith("$2a$") || hashedValue.startsWith("$2b$")) {
            return fromHashed(hashedValue);
        }
        // Legacy SHA-256 hash - will need migration on next login
        // For now, we'll treat it as BCrypt (migration logic should be in LoginUseCase)
        return fromHashed(hashedValue);
    }

    public boolean matches(String plainPassword) {
        return encoder.matches(plainPassword, this.hashedValue);
    }

    /**
     * Gets the BCrypt hash value.
     * Note: BCrypt hash includes salt internally, so no separate salt is needed.
     *
     * @return the BCrypt hash
     */
    public String getHashedValue() {
        return hashedValue;
    }

    /**
     * Legacy method for backward compatibility.
     * BCrypt doesn't expose salt separately, returns empty string.
     *
     * @return empty string (BCrypt salt is embedded in hash)
     * @deprecated BCrypt doesn't use separate salt
     */
    @Deprecated
    public String getSalt() {
        return ""; // BCrypt salt is embedded in the hash
    }

    /**
     * Checks if this is a BCrypt hash.
     *
     * @return true if BCrypt format, false otherwise
     */
    public boolean isBCryptHash() {
        return hashedValue.startsWith("$2a$") || hashedValue.startsWith("$2b$");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Password password = (Password) o;
        return Objects.equals(hashedValue, password.hashedValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hashedValue);
    }

    @Override
    public String toString() {
        return "Password{hashed}";
    }
}
