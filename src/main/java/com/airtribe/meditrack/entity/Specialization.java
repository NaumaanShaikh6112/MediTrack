package com.airtribe.meditrack.entity;

/**
 * Supported medical specializations for doctors.
 */
public enum Specialization {
    GENERAL_PHYSICIAN("General Physician", 500.0),
    CARDIOLOGIST("Cardiologist", 1200.0),
    DERMATOLOGIST("Dermatologist", 800.0),
    PEDIATRICIAN("Pediatrician", 700.0),
    ORTHOPEDIC("Orthopedic", 1000.0),
    NEUROLOGIST("Neurologist", 1500.0);

    private final String displayName;
    private final double defaultFee;

    Specialization(String displayName, double defaultFee) {
        this.displayName = displayName;
        this.defaultFee = defaultFee;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getDefaultFee() {
        return defaultFee;
    }

    public static Specialization fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Specialization cannot be null");
        }
        String normalized = value.trim().toUpperCase().replace(" ", "_");
        for (Specialization spec : values()) {
            if (spec.name().equals(normalized) || spec.displayName.equalsIgnoreCase(value.trim())) {
                return spec;
            }
        }
        throw new IllegalArgumentException("Unknown specialization: " + value);
    }
}
