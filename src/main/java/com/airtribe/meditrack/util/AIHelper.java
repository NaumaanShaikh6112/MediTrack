package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Rule-based assistant for recommending doctor specializations from symptoms
 * and suggesting available appointment slots.
 */
public final class AIHelper {

    private AIHelper() {
    }

    public static Specialization recommendSpecialization(String symptoms) {
        if (symptoms == null || symptoms.trim().isEmpty()) {
            return Specialization.GENERAL_PHYSICIAN;
        }
        String text = symptoms.toLowerCase();
        if (text.contains("chest") || text.contains("heart") || text.contains("bp")
                || text.contains("palpitation")) {
            return Specialization.CARDIOLOGIST;
        }
        if (text.contains("skin") || text.contains("rash") || text.contains("acne")
                || text.contains("allergy") || text.contains("itch")) {
            return Specialization.DERMATOLOGIST;
        }
        if (text.contains("child") || text.contains("baby") || text.contains("infant")
                || text.contains("pediatric")) {
            return Specialization.PEDIATRICIAN;
        }
        if (text.contains("bone") || text.contains("joint") || text.contains("knee")
                || text.contains("fracture") || text.contains("back pain")) {
            return Specialization.ORTHOPEDIC;
        }
        if (text.contains("migraine") || text.contains("headache") || text.contains("nerve")
                || text.contains("dizzy") || text.contains("seizure")) {
            return Specialization.NEUROLOGIST;
        }
        return Specialization.GENERAL_PHYSICIAN;
    }

    public static List<String> suggestAvailableSlots(
            Doctor doctor,
            LocalDate date,
            List<Appointment> existingAppointments) {
        if (doctor == null || date == null) {
            return new ArrayList<>();
        }
        Set<String> bookedSlots = existingAppointments.stream()
                .filter(a -> a.getDoctor().getId().equals(doctor.getId()))
                .filter(a -> a.getDate().equals(date))
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .map(Appointment::getTimeSlot)
                .collect(Collectors.toSet());

        return doctor.getAvailableSlots().stream()
                .filter(slot -> !bookedSlots.contains(slot))
                .collect(Collectors.toList());
    }
}
