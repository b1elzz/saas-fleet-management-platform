package com.fleet.auth.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO for tenant registration request.
 */
public record RegisterTenantRequest(
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    String name,

    @NotBlank(message = "Company name is required")
    @Size(min = 2, max = 200, message = "Company name must be between 2 and 200 characters")
    String companyName,

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String contactEmail,

    @NotBlank(message = "Document number is required")
    @Size(min = 11, max = 18, message = "Document number must be between 11 and 18 characters")
    String documentNumber,

    @NotBlank(message = "Admin name is required")
    @Size(min = 2, max = 100, message = "Admin name must be between 2 and 100 characters")
    String adminName,

    @NotBlank(message = "Admin email is required")
    @Email(message = "Admin email must be valid")
    String adminEmail,

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    String password
) {
}

