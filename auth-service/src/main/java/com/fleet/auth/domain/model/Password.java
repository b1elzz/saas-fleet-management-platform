package com.fleet.auth.domain.model;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

/**
 * Value Object representing a password.
 * Handles hashing and validation.
 */
public final class Password {

    private static final int MIN_LENGTH = 8;
    private static final int SALT_LENGTH = 16;
    private static final String HASH_ALGORITHM = "SHA-256";

    private final String hashedValue;
    private final String salt;

    private Password(String hashedValue, String salt) {
        this.hashedValue = hashedValue;
        this.salt = salt;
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

        String salt = generateSalt();
        String hashedValue = hashPassword(plainPassword, salt);
        return new Password(hashedValue, salt);
    }

    public static Password fromHashed(String hashedValue, String salt) {
        if (hashedValue == null || hashedValue.isBlank()) {
            throw new IllegalArgumentException("Hashed password cannot be null or blank");
        }
        if (salt == null || salt.isBlank()) {
            throw new IllegalArgumentException("Salt cannot be null or blank");
        }
        return new Password(hashedValue, salt);
    }

    public boolean matches(String plainPassword) {
        String hashedInput = hashPassword(plainPassword, this.salt);
        return this.hashedValue.equals(hashedInput);
    }

    private static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[SALT_LENGTH];
        random.nextBytes(saltBytes);
        return Base64.getEncoder().encodeToString(saltBytes);
    }

    private static String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGORITHM);
            digest.update(salt.getBytes());
            byte[] hashBytes = digest.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hashing algorithm not available", e);
        }
    }

    public String getHashedValue() {
        return hashedValue;
    }

    public String getSalt() {
        return salt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Password password = (Password) o;
        return Objects.equals(hashedValue, password.hashedValue) &&
               Objects.equals(salt, password.salt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hashedValue, salt);
    }

    @Override
    public String toString() {
        return "Password{hashed}";
    }
}

