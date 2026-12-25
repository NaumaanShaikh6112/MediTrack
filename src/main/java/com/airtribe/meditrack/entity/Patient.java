package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.Validator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a clinic patient with blood group and mutable medical history (deep-cloned via Cloneable).
 */
public class Patient extends Person implements Cloneable, Searchable {

    private String bloodGroup;
    private List<String> medicalHistory;

    public Patient(String id, String name, int age, String phone, String email,
                   String bloodGroup) throws InvalidDataException {
        this(id, name, age, phone, email, bloodGroup, new ArrayList<>());
    }

    public Patient(String id, String name, int age, String phone, String email,
                   String bloodGroup, List<String> medicalHistory) throws InvalidDataException {
        super(id, name, age, phone, email);
        setBloodGroup(bloodGroup);
        this.medicalHistory = medicalHistory == null ? new ArrayList<>() : new ArrayList<>(medicalHistory);
    }

    @Override
    public String getEntityType() {
        return "Patient";
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) throws InvalidDataException {
        Validator.validateNonEmpty(bloodGroup, "Blood group");
        this.bloodGroup = bloodGroup.trim().toUpperCase();
    }

    public List<String> getMedicalHistory() {
        return Collections.unmodifiableList(medicalHistory);
    }

    public void addMedicalHistoryNote(String note) throws InvalidDataException {
        Validator.validateNonEmpty(note, "Medical history note");
        this.medicalHistory.add(note.trim());
    }

    /**
     * Shallow copy helper for demonstrating shallow vs deep cloning in tests.
     */
    public Patient shallowCopy() {
        try {
            return (Patient) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloneable is implemented", e);
        }
    }

    /**
     * Deep copy: clones the Patient and creates an independent copy of the mutable medicalHistory list.
     */
    @Override
    public Patient clone() {
        try {
            Patient cloned = (Patient) super.clone();
            cloned.medicalHistory = new ArrayList<>(this.medicalHistory);
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Cloneable is implemented", e);
        }
    }

    @Override
    public boolean matches(String query) {
        return containsIgnoreCase(getId(), query)
                || containsIgnoreCase(getName(), query)
                || containsIgnoreCase(bloodGroup, query)
                || String.valueOf(getAge()).equals(query == null ? "" : query.trim());
    }

    @Override
    public String toString() {
        return String.format("Patient[id=%s, name=%s, age=%d, bloodGroup=%s, history=%s]",
                getId(), getName(), getAge(), bloodGroup, medicalHistory);
    }
}
