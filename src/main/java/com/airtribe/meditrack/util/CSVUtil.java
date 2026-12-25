package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * CSV persistence utility using try-with-resources and String.split(",").
 */
public final class CSVUtil {

    private CSVUtil() {
    }

    private static void ensureParentDirectory(String filePath) {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    public static void saveDoctors(List<Doctor> doctors, String filePath) throws IOException {
        ensureParentDirectory(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("id,name,age,phone,email,specialization,consultationFee,availableSlots");
            writer.newLine();
            for (Doctor d : doctors) {
                String slotsJoined = String.join(";", d.getAvailableSlots());
                writer.write(String.join(",",
                        sanitize(d.getId()),
                        sanitize(d.getName()),
                        String.valueOf(d.getAge()),
                        sanitize(d.getPhone()),
                        sanitize(d.getEmail()),
                        d.getSpecialization().name(),
                        String.valueOf(d.getConsultationFee()),
                        sanitize(slotsJoined)
                ));
                writer.newLine();
            }
        }
    }

    public static List<Doctor> loadDoctors(String filePath) throws IOException, InvalidDataException {
        List<Doctor> doctors = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return doctors;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 8) {
                    throw new InvalidDataException("Malformed doctor CSV row: " + line);
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                int age = Integer.parseInt(parts[2].trim());
                String phone = parts[3].trim();
                String email = parts[4].trim();
                Specialization spec = Specialization.valueOf(parts[5].trim());
                double fee = Double.parseDouble(parts[6].trim());
                List<String> slots = parts[7].trim().isEmpty()
                        ? new ArrayList<>()
                        : Arrays.asList(parts[7].trim().split(";"));
                doctors.add(new Doctor(id, name, age, phone, email, spec, fee, slots));
                IdGenerator.getInstance().syncCounter("DOC", id);
            }
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Invalid numeric value in doctors CSV", e);
        }
        return doctors;
    }

    public static void savePatients(List<Patient> patients, String filePath) throws IOException {
        ensureParentDirectory(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("id,name,age,phone,email,bloodGroup,medicalHistory");
            writer.newLine();
            for (Patient p : patients) {
                String historyJoined = String.join(";", p.getMedicalHistory());
                writer.write(String.join(",",
                        sanitize(p.getId()),
                        sanitize(p.getName()),
                        String.valueOf(p.getAge()),
                        sanitize(p.getPhone()),
                        sanitize(p.getEmail()),
                        sanitize(p.getBloodGroup()),
                        sanitize(historyJoined)
                ));
                writer.newLine();
            }
        }
    }

    public static List<Patient> loadPatients(String filePath) throws IOException, InvalidDataException {
        List<Patient> patients = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return patients;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 7) {
                    throw new InvalidDataException("Malformed patient CSV row: " + line);
                }
                String id = parts[0].trim();
                String name = parts[1].trim();
                int age = Integer.parseInt(parts[2].trim());
                String phone = parts[3].trim();
                String email = parts[4].trim();
                String bloodGroup = parts[5].trim();
                List<String> history = parts[6].trim().isEmpty()
                        ? new ArrayList<>()
                        : Arrays.asList(parts[6].trim().split(";"));
                patients.add(new Patient(id, name, age, phone, email, bloodGroup, history));
                IdGenerator.getInstance().syncCounter("PAT", id);
            }
        } catch (NumberFormatException e) {
            throw new InvalidDataException("Invalid numeric value in patients CSV", e);
        }
        return patients;
    }

    public static void saveAppointments(List<Appointment> appointments, String filePath) throws IOException {
        ensureParentDirectory(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("id,doctorId,patientId,date,timeSlot,status,notes");
            writer.newLine();
            for (Appointment a : appointments) {
                writer.write(String.join(",",
                        sanitize(a.getId()),
                        sanitize(a.getDoctor().getId()),
                        sanitize(a.getPatient().getId()),
                        DateUtil.formatDate(a.getDate()),
                        sanitize(a.getTimeSlot()),
                        a.getStatus().name(),
                        sanitize(a.getNotes())
                ));
                writer.newLine();
            }
        }
    }

    public static List<Appointment> loadAppointments(
            String filePath,
            Map<String, Doctor> doctorMap,
            Map<String, Patient> patientMap) throws IOException, InvalidDataException {
        List<Appointment> appointments = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return appointments;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length < 7) {
                    throw new InvalidDataException("Malformed appointment CSV row: " + line);
                }
                String id = parts[0].trim();
                Doctor doctor = doctorMap.get(parts[1].trim());
                Patient patient = patientMap.get(parts[2].trim());
                if (doctor == null || patient == null) {
                    throw new InvalidDataException("Missing doctor or patient for appointment: " + id);
                }
                LocalDate date = DateUtil.parseDate(parts[3].trim());
                String slot = parts[4].trim();
                AppointmentStatus status = AppointmentStatus.valueOf(parts[5].trim());
                String notes = parts[6].trim();
                appointments.add(new Appointment(id, doctor, patient, date, slot, status, notes));
                IdGenerator.getInstance().syncCounter("APT", id);
            }
        }
        return appointments;
    }

    private static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        return input.replace(",", " ").replace("\n", " ").replace("\r", " ").trim();
    }
}
