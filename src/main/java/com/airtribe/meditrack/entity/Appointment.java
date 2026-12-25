package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DateUtil;
import com.airtribe.meditrack.util.Validator;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Represents a scheduled appointment between a Doctor and a Patient.
 * Implements Cloneable with deep copy of nested Patient and Doctor objects.
 */
public class Appointment extends MedicalEntity implements Cloneable {

    private Doctor doctor;
    private Patient patient;
    private LocalDate date;
    private String timeSlot;
    private AppointmentStatus status;
    private String notes;

    public Appointment(String id, Doctor doctor, Patient patient, LocalDate date,
                       String timeSlot, AppointmentStatus status, String notes) throws InvalidDataException {
        super(id);
        setDoctor(doctor);
        setPatient(patient);
        setDate(date);
        setTimeSlot(timeSlot);
        setStatus(status);
        this.notes = notes == null ? "" : notes.trim();
    }

    @Override
    public String getEntityType() {
        return "Appointment";
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) throws InvalidDataException {
        Validator.validateNotNull(doctor, "Doctor");
        this.doctor = doctor;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) throws InvalidDataException {
        Validator.validateNotNull(patient, "Patient");
        this.patient = patient;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) throws InvalidDataException {
        Validator.validateNotNull(date, "Appointment date");
        this.date = date;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) throws InvalidDataException {
        Validator.validateNonEmpty(timeSlot, "Time slot");
        this.timeSlot = timeSlot.trim();
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void setStatus(AppointmentStatus status) throws InvalidDataException {
        Validator.validateNotNull(status, "Appointment status");
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes.trim();
    }

    /**
     * Deep copy: clones nested Patient and creates a fresh Doctor copy so mutating the clone
     * never affects the original Appointment's nested objects.
     */
    @Override
    public Appointment clone() {
        try {
            Appointment cloned = (Appointment) super.clone();
            cloned.patient = this.patient.clone();
            cloned.doctor = new Doctor(
                    this.doctor.getId(),
                    this.doctor.getName(),
                    this.doctor.getAge(),
                    this.doctor.getPhone(),
                    this.doctor.getEmail(),
                    this.doctor.getSpecialization(),
                    this.doctor.getConsultationFee(),
                    new ArrayList<>(this.doctor.getAvailableSlots())
            );
            return cloned;
        } catch (CloneNotSupportedException | InvalidDataException e) {
            throw new AssertionError("Failed to deep clone Appointment", e);
        }
    }

    @Override
    public String toString() {
        return String.format("Appointment[id=%s, doctor=%s (%s), patient=%s, date=%s, slot=%s, status=%s]",
                getId(), doctor.getName(), doctor.getId(), patient.getName(),
                DateUtil.formatDate(date), timeSlot, status);
    }
}
