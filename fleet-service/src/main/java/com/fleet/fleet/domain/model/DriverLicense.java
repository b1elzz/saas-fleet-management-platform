package com.fleet.fleet.domain.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Set;

/**
 * Value Object representing a driver's license.
 * Contains license number, category, and expiration date.
 */
public final class DriverLicense {

    private final String number;
    private final Set<Category> categories;
    private final LocalDate expirationDate;

    private DriverLicense(String number, Set<Category> categories, LocalDate expirationDate) {
        this.number = number;
        this.categories = Set.copyOf(categories);
        this.expirationDate = expirationDate;
    }

    public static DriverLicense of(String number, Set<Category> categories, LocalDate expirationDate) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("License number cannot be null or blank");
        }
        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException("At least one category is required");
        }
        if (expirationDate == null) {
            throw new IllegalArgumentException("Expiration date cannot be null");
        }
        
        String normalized = number.trim().toUpperCase().replaceAll("[^A-Z0-9]", "");
        
        if (normalized.length() < 9 || normalized.length() > 11) {
            throw new IllegalArgumentException("Invalid license number format");
        }
        
        return new DriverLicense(normalized, categories, expirationDate);
    }

    public static DriverLicense fromExisting(String number, Set<Category> categories, LocalDate expirationDate) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("License number cannot be null or blank");
        }
        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException("At least one category is required");
        }
        if (expirationDate == null) {
            throw new IllegalArgumentException("Expiration date cannot be null");
        }
        return new DriverLicense(number, categories, expirationDate);
    }

    public String getNumber() {
        return number;
    }

    public Set<Category> getCategories() {
        return categories;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public boolean isExpired() {
        return LocalDate.now().isAfter(expirationDate);
    }

    public boolean isExpiringSoon(int days) {
        return LocalDate.now().plusDays(days).isAfter(expirationDate);
    }

    public boolean hasCategory(Category category) {
        return categories.contains(category);
    }

    public boolean canDrive(VehicleType vehicleType) {
        return vehicleType.getRequiredCategories().stream()
                .anyMatch(categories::contains);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DriverLicense that = (DriverLicense) o;
        return Objects.equals(number, that.number);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }

    @Override
    public String toString() {
        return "DriverLicense{" +
                "number='" + number + '\'' +
                ", categories=" + categories +
                ", expirationDate=" + expirationDate +
                '}';
    }

    /**
     * Brazilian driver's license categories.
     */
    public enum Category {
        A("Motorcycles"),
        B("Cars up to 3.5 tons"),
        C("Trucks over 3.5 tons"),
        D("Buses and minibuses"),
        E("Articulated vehicles");

        private final String description;

        Category(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}

