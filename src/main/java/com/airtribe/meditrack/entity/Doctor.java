package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.Validator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a clinic doctor with a medical specialization and consultation fee.
 */
public class Doctor extends Person implements Searchable {

    private Specialization specialization;
    private double consultationFee;
    private final List<String> availableSlots;

    public Doctor(String id, String name, int age, String phone, String email,
                  Specialization specialization, double consultationFee) throws InvalidDataException {
        this(id, name, age, phone, email, specialization, consultationFee,
                List.of("09:00", "10:00", "11:00", "14:00", "15:00", "16:00"));
    }

    public Doctor(String id, String name, int age, String phone, String email,
                  Specialization specialization, double consultationFee,
                  List<String> availableSlots) throws InvalidDataException {
        super(id, name, age, phone, email);
        setSpecialization(specialization);
        setConsultationFee(consultationFee);
        this.availableSlots = new ArrayList<>();
        if (availableSlots != null) {
            this.availableSlots.addAll(availableSlots);
        }
    }

    @Override
    public String getEntityType() {
        return "Doctor";
    }

    public Specialization getSpecialization() {
        return specialization;
    }

    public void setSpecialization(Specialization specialization) throws InvalidDataException {
        Validator.validateNotNull(specialization, "Specialization");
        this.specialization = specialization;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) throws InvalidDataException {
        Validator.validatePositiveAmount(consultationFee, "Consultation fee");
        this.consultationFee = consultationFee;
    }

    public List<String> getAvailableSlots() {
        return Collections.unmodifiableList(availableSlots);
    }

    public void addAvailableSlot(String slot) throws InvalidDataException {
        Validator.validateNonEmpty(slot, "Slot");
        if (!availableSlots.contains(slot.trim())) {
            availableSlots.add(slot.trim());
        }
    }

    public boolean removeAvailableSlot(String slot) {
        return availableSlots.remove(slot);
    }

    @Override
    public boolean matches(String query) {
        return containsIgnoreCase(getId(), query)
                || containsIgnoreCase(getName(), query)
                || containsIgnoreCase(specialization.getDisplayName(), query)
                || containsIgnoreCase(specialization.name(), query);
    }

    @Override
    public String toString() {
        return String.format("Doctor[id=%s, name=%s, spec=%s, fee=Rs.%.2f, slots=%s]",
                getId(), getName(), specialization.getDisplayName(), consultationFee, availableSlots);
    }
}
