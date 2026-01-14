package com.fleet.auth.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Tenant Aggregate Root.
 * Represents a company/organization using the system (multi-tenancy).
 */
public class Tenant {

    private UUID id;
    private String name;
    private String companyName;
    private Email contactEmail;
    private String documentNumber;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Tenant() {
        this.id = UUID.randomUUID();
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Tenant(String name, String companyName, Email contactEmail, String documentNumber) {
        this();
        this.setName(name);
        this.setCompanyName(companyName);
        this.setContactEmail(contactEmail);
        this.setDocumentNumber(documentNumber);
    }

    public void activate() {
        this.active = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void updateContactEmail(Email newEmail) {
        if (newEmail == null) {
            throw new IllegalArgumentException("Contact email cannot be null");
        }
        this.contactEmail = newEmail;
        this.updatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Tenant ID cannot be null");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Tenant name cannot be null or blank");
        }
        this.name = name.trim();
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Company name cannot be null or blank");
        }
        this.companyName = companyName.trim();
    }

    public Email getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(Email contactEmail) {
        if (contactEmail == null) {
            throw new IllegalArgumentException("Contact email cannot be null");
        }
        this.contactEmail = contactEmail;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        if (documentNumber == null || documentNumber.isBlank()) {
            throw new IllegalArgumentException("Document number cannot be null or blank");
        }
        this.documentNumber = documentNumber.trim();
    }

    public boolean isActive() {
        return active;
    }

    /**
     * Package-private setter for persistence layer only.
     * Use activate() or deactivate() for domain operations.
     */
    void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Tenant tenant = (Tenant) o;
        return Objects.equals(id, tenant.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

