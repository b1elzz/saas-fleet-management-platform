package com.fleet.auth.domain.model;

import java.util.Objects;

/**
 * Permission entity representing a system permission.
 * Used by roles to define access control.
 */
public class Permission {

    private Long id;
    private String name;
    private String description;
    private String resource;
    private String action;

    private Permission() {
    }

    public Permission(String name, String resource, String action) {
        this.setName(name);
        this.setResource(resource);
        this.setAction(action);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Permission name cannot be null or blank");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getResource() {
        return resource;
    }

    public void setResource(String resource) {
        if (resource == null || resource.isBlank()) {
            throw new IllegalArgumentException("Permission resource cannot be null or blank");
        }
        this.resource = resource.trim();
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Permission action cannot be null or blank");
        }
        this.action = action.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Permission that = (Permission) o;
        return Objects.equals(id, that.id) && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}

