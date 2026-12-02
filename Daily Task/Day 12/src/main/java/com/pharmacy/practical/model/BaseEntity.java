package com.pharmacy.practical.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstract base entity providing identity and creation timestamp across domain objects.
 */
public abstract class BaseEntity {

    private final String id;
    private final LocalDateTime createdAt;

    protected BaseEntity(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Entity ID must not be null or blank.");
        }
        this.id = id.trim().toUpperCase();
        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BaseEntity that = (BaseEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

