package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer for managing doctors, dynamic search, and stream-based analytics.
 */
public class DoctorService {

    private final DataStore<Doctor> doctorStore = new DataStore<>();

    public Doctor addDoctor(String name, int age, String phone, String email,
                            Specialization specialization, double consultationFee) throws InvalidDataException {
        String id = IdGenerator.getInstance().nextDoctorId();
        Doctor doctor = new Doctor(id, name, age, phone, email, specialization, consultationFee);
        doctorStore.add(doctor);
        return doctor;
    }

    public void registerLoadedDoctor(Doctor doctor) throws InvalidDataException {
        doctorStore.add(doctor);
    }

    public Optional<Doctor> getDoctorById(String id) {
        return doctorStore.findById(id);
    }

    public List<Doctor> getAllDoctors() {
        return doctorStore.getAll();
    }

    public boolean updateDoctorFee(String id, double newFee) throws InvalidDataException {
        Optional<Doctor> opt = doctorStore.findById(id);
        if (opt.isEmpty()) {
            return false;
        }
        opt.get().setConsultationFee(newFee);
        return true;
    }

    public boolean deleteDoctor(String id) {
        return doctorStore.removeById(id);
    }

    public List<Doctor> searchDoctors(String query) {
        return doctorStore.filter(d -> d.matches(query));
    }

    public List<Doctor> filterBySpecialization(Specialization specialization) {
        return doctorStore.getAll().stream()
                .filter(d -> d.getSpecialization() == specialization)
                .collect(Collectors.toList());
    }

    public double getAverageConsultationFee() {
        return doctorStore.getAll().stream()
                .mapToDouble(Doctor::getConsultationFee)
                .average()
                .orElse(0.0);
    }

    public List<Doctor> getDoctorsSortedByFee() {
        return doctorStore.getAll().stream()
                .sorted(Comparator.comparingDouble(Doctor::getConsultationFee))
                .collect(Collectors.toList());
    }

    public void clearAll() {
        doctorStore.clear();
    }
}
