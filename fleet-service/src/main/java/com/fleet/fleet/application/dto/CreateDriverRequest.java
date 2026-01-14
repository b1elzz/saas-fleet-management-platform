package com.fleet.fleet.application.dto;

import com.fleet.fleet.domain.model.DriverLicense;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.Set;

/**
 * DTO for creating a new driver.
 */
public record CreateDriverRequest(
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,

    @NotBlank(message = "Phone is required")
    @Size(min = 10, max = 15, message = "Phone must be between 10 and 15 characters")
    String phone,

    @NotBlank(message = "Document number is required")
    @Size(min = 11, max = 14, message = "Document number must be between 11 and 14 characters")
    String documentNumber,

    @NotBlank(message = "License number is required")
    String licenseNumber,

    @NotNull(message = "License categories are required")
    @Size(min = 1, message = "At least one license category is required")
    Set<DriverLicense.Category> licenseCategories,

    @NotNull(message = "License expiration date is required")
    @Future(message = "License expiration date must be in the future")
    LocalDate licenseExpirationDate
) {}

