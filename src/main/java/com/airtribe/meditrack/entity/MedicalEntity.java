package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.Validator;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Abstract base class for all persistent medical domain entities.
 */
public abstract class MedicalEntity {

    private static int totalEntitiesCreated = 0;

    private final String id;
    private final LocalDateTime createdAt;

    static {
        totalEntitiesCreated = 0;
    }

    protected MedicalEntity(String id) throws InvalidDataException {
        Validator.validateNonEmpty(id, "ID");
        this.id = id.trim();
        this.createdAt = LocalDateTime.now();
        totalEntitiesCreated++;
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public static int getTotalEntitiesCreated() {
        return totalEntitiesCreated;
    }

    public abstract String getEntityType();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MedicalEntity that = (MedicalEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
