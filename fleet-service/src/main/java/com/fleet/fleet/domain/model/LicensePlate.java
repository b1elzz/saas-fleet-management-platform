package com.fleet.fleet.domain.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value Object representing a vehicle license plate.
 * Immutable and validated on creation.
 */
public final class LicensePlate {

    private static final Pattern BRAZILIAN_PLATE_PATTERN = Pattern.compile("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$");
    private static final Pattern MERCOSUL_PLATE_PATTERN = Pattern.compile("^[A-Z]{3}[0-9][A-Z][0-9]{2}$");
    
    private final String value;

    private LicensePlate(String value) {
        this.value = value;
    }

    public static LicensePlate of(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("License plate cannot be null or blank");
        }
        
        String normalized = normalize(value);
        
        if (!isValid(normalized)) {
            throw new IllegalArgumentException("Invalid license plate format: " + value);
        }
        
        return new LicensePlate(normalized);
    }

    public static LicensePlate fromExisting(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("License plate cannot be null or blank");
        }
        return new LicensePlate(value.toUpperCase().trim());
    }

    private static String normalize(String value) {
        return value.toUpperCase()
                .trim()
                .replaceAll("[^A-Z0-9]", "");
    }

    private static boolean isValid(String value) {
        return BRAZILIAN_PLATE_PATTERN.matcher(value).matches() 
                || MERCOSUL_PLATE_PATTERN.matcher(value).matches();
    }

    public String getValue() {
        return value;
    }

    public String getFormatted() {
        if (value.length() == 7) {
            return value.substring(0, 3) + "-" + value.substring(3);
        }
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LicensePlate that = (LicensePlate) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return getFormatted();
    }
}

