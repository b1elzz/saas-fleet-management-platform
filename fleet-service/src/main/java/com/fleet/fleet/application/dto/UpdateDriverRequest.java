package com.fleet.fleet.application.dto;

import com.fleet.fleet.domain.model.DriverLicense;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.Set;

/**
 * DTO for updating an existing driver.
 */
public record UpdateDriverRequest(
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,

    @Email(message = "Email must be valid")
    String email,

    @Size(min = 10, max = 15, message = "Phone must be between 10 and 15 characters")
    String phone,

    String licenseNumber,

    Set<DriverLicense.Category> licenseCategories,

    @Future(message = "License expiration date must be in the future")
    LocalDate licenseExpirationDate
) {}

