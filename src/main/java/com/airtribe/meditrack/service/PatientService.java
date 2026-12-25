package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer for managing patients and overloaded search operations.
 */
public class PatientService {

    private final DataStore<Patient> patientStore = new DataStore<>();

    public Patient addPatient(String name, int age, String phone, String email,
                              String bloodGroup) throws InvalidDataException {
        String id = IdGenerator.getInstance().nextPatientId();
        Patient patient = new Patient(id, name, age, phone, email, bloodGroup);
        patientStore.add(patient);
        return patient;
    }

    public void registerLoadedPatient(Patient patient) throws InvalidDataException {
        patientStore.add(patient);
    }

    public Optional<Patient> getPatientById(String id) {
        return patientStore.findById(id);
    }

    public List<Patient> getAllPatients() {
        return patientStore.getAll();
    }

    public boolean updatePatientPhone(String id, String newPhone) throws InvalidDataException {
        Optional<Patient> opt = patientStore.findById(id);
        if (opt.isEmpty()) {
            return false;
        }
        opt.get().setPhone(newPhone);
        return true;
    }

    public boolean deletePatient(String id) {
        return patientStore.removeById(id);
    }

    // Overloaded searchPatient #1: search by name or ID query
    public List<Patient> searchPatient(String query) {
        return patientStore.filter(p -> p.matches(query));
    }

    // Overloaded searchPatient #2: search by exact age
    public List<Patient> searchPatient(int age) {
        return patientStore.getAll().stream()
                .filter(p -> p.getAge() == age)
                .collect(Collectors.toList());
    }

    // Overloaded searchPatient #3: search by name AND age
    public List<Patient> searchPatient(String name, int age) {
        String target = name == null ? "" : name.trim().toLowerCase();
        return patientStore.getAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(target) && p.getAge() == age)
                .collect(Collectors.toList());
    }

    public void clearAll() {
        patientStore.clear();
    }
}
