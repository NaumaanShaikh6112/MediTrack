package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.service.AppointmentService;
import com.airtribe.meditrack.service.DoctorService;
import com.airtribe.meditrack.service.PatientService;
import com.airtribe.meditrack.util.AIHelper;
import com.airtribe.meditrack.util.CSVUtil;
import com.airtribe.meditrack.util.DateUtil;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Console entry point for MediTrack — Clinic & Appointment Management System.
 * Supports --loadData command-line flag to load persisted CSV data at startup.
 */
public class Main {

    private static final DoctorService doctorService = new DoctorService();
    private static final PatientService patientService = new PatientService();
    private static final AppointmentService appointmentService = new AppointmentService();

    public static void main(String[] args) {
        appointmentService.addObserver(System.out::println);

        boolean loadData = false;
        for (String arg : args) {
            if ("--loadData".equalsIgnoreCase(arg)) {
                loadData = true;
                break;
            }
        }

        if (loadData) {
            loadAllFromCSV();
        } else {
            seedSampleData();
        }

        runConsoleMenu();
    }

    private static void runConsoleMenu() {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("====================================================");
        System.out.println("  " + Constants.APP_NAME + " v" + Constants.APP_VERSION);
        System.out.println("====================================================");

        while (running) {
            printMenu();
            System.out.print("Select option: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        addDoctorUI(scanner);
                        break;
                    case "2":
                        listDoctorsUI();
                        break;
                    case "3":
                        addPatientUI(scanner);
                        break;
                    case "4":
                        searchPatientUI(scanner);
                        break;
                    case "5":
                        bookAppointmentUI(scanner);
                        break;
                    case "6":
                        listAppointmentsUI();
                        break;
                    case "7":
                        cancelAppointmentUI(scanner);
                        break;
                    case "8":
                        generateBillUI(scanner);
                        break;
                    case "9":
                        aiHelperUI(scanner);
                        break;
                    case "10":
                        analyticsUI();
                        break;
                    case "11":
                        saveAllToCSV();
                        break;
                    case "12":
                        loadAllFromCSV();
                        break;
                    case "0":
                        running = false;
                        System.out.println("Exiting MediTrack. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("-------------------- MAIN MENU ---------------------");
        System.out.println("1.  Add Doctor");
        System.out.println("2.  View All Doctors");
        System.out.println("3.  Add Patient");
        System.out.println("4.  Search Patient (ID/Name/Age)");
        System.out.println("5.  Book Appointment");
        System.out.println("6.  View All Appointments");
        System.out.println("7.  Cancel Appointment");
        System.out.println("8.  Generate Bill");
        System.out.println("9.  AI Helper (Symptom Recommendation & Slots)");
        System.out.println("10. Clinic Analytics (Streams)");
        System.out.println("11. Save Data to CSV");
        System.out.println("12. Load Data from CSV");
        System.out.println("0.  Exit");
    }

    private static void addDoctorUI(Scanner scanner) throws InvalidDataException {
        System.out.print("Doctor Name: ");
        String name = scanner.nextLine();
        System.out.print("Age: ");
        int age = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Phone (10 digits): ");
        String phone = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Specialization (GENERAL_PHYSICIAN, CARDIOLOGIST, DERMATOLOGIST, PEDIATRICIAN, ORTHOPEDIC, NEUROLOGIST): ");
        Specialization spec = Specialization.fromString(scanner.nextLine());
        System.out.print("Consultation Fee: ");
        double fee = Double.parseDouble(scanner.nextLine().trim());

        Doctor doctor = doctorService.addDoctor(name, age, phone, email, spec, fee);
        System.out.println("Added: " + doctor);
    }

    private static void listDoctorsUI() {
        List<Doctor> doctors = doctorService.getAllDoctors();
        if (doctors.isEmpty()) {
            System.out.println("No doctors registered.");
            return;
        }
        doctors.forEach(System.out::println);
    }

    private static void addPatientUI(Scanner scanner) throws InvalidDataException {
        System.out.print("Patient Name: ");
        String name = scanner.nextLine();
        System.out.print("Age: ");
        int age = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Phone (10 digits): ");
        String phone = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Blood Group (e.g., O+, A-): ");
        String bloodGroup = scanner.nextLine();

        Patient patient = patientService.addPatient(name, age, phone, email, bloodGroup);
        System.out.println("Added: " + patient);
    }

    private static void searchPatientUI(Scanner scanner) {
        System.out.print("Enter Patient ID/Name or numeric Age: ");
        String input = scanner.nextLine().trim();
        List<Patient> results;
        if (input.matches("\\d+")) {
            results = patientService.searchPatient(Integer.parseInt(input));
        } else {
            results = patientService.searchPatient(input);
        }
        if (results.isEmpty()) {
            System.out.println("No matching patients found.");
        } else {
            results.forEach(System.out::println);
        }
    }

    private static void bookAppointmentUI(Scanner scanner) throws InvalidDataException {
        System.out.print("Doctor ID: ");
        String docId = scanner.nextLine().trim();
        Doctor doctor = doctorService.getDoctorById(docId)
                .orElseThrow(() -> new InvalidDataException("Doctor not found: " + docId));

        System.out.print("Patient ID: ");
        String patId = scanner.nextLine().trim();
        Patient patient = patientService.getPatientById(patId)
                .orElseThrow(() -> new InvalidDataException("Patient not found: " + patId));

        System.out.print("Date (yyyy-MM-dd): ");
        LocalDate date = DateUtil.parseDate(scanner.nextLine());
        List<String> available = AIHelper.suggestAvailableSlots(doctor, date, appointmentService.getAllAppointments());
        System.out.println("Available slots: " + available);
        System.out.print("Choose Time Slot (e.g., 10:00): ");
        String slot = scanner.nextLine().trim();
        System.out.print("Notes: ");
        String notes = scanner.nextLine();

        Appointment apt = appointmentService.bookAppointment(doctor, patient, date, slot, notes);
        System.out.println("Booked: " + apt);
    }

    private static void listAppointmentsUI() {
        List<Appointment> appointments = appointmentService.getAllAppointments();
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        appointments.forEach(System.out::println);
    }

    private static void cancelAppointmentUI(Scanner scanner)
            throws AppointmentNotFoundException, InvalidDataException {
        System.out.print("Appointment ID to cancel: ");
        String id = scanner.nextLine().trim();
        Appointment apt = appointmentService.cancelAppointment(id);
        System.out.println("Cancelled: " + apt);
    }

    private static void generateBillUI(Scanner scanner)
            throws AppointmentNotFoundException, InvalidDataException {
        System.out.print("Appointment ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Bill Type (STANDARD, EMERGENCY, FOLLOW_UP): ");
        Bill.BillType type = Bill.BillType.valueOf(scanner.nextLine().trim().toUpperCase());
        BillSummary summary = appointmentService.generateBill(id, type);
        System.out.println(summary);
    }

    private static void aiHelperUI(Scanner scanner) throws InvalidDataException {
        System.out.print("Describe symptoms: ");
        String symptoms = scanner.nextLine();
        Specialization recommended = AIHelper.recommendSpecialization(symptoms);
        System.out.println("Recommended Specialization: " + recommended.getDisplayName());

        List<Doctor> matchingDoctors = doctorService.filterBySpecialization(recommended);
        if (matchingDoctors.isEmpty()) {
            System.out.println("No doctors available for this specialization right now.");
            return;
        }
        System.out.print("Check slots for date (yyyy-MM-dd): ");
        LocalDate date = DateUtil.parseDate(scanner.nextLine());
        for (Doctor d : matchingDoctors) {
            List<String> slots = AIHelper.suggestAvailableSlots(d, date, appointmentService.getAllAppointments());
            System.out.println(" - " + d.getName() + " (" + d.getId() + "): " + slots);
        }
    }

    private static void analyticsUI() {
        System.out.printf("Average Doctor Consultation Fee: Rs. %.2f%n",
                doctorService.getAverageConsultationFee());
        System.out.println("Appointments per Doctor:");
        Map<String, Long> counts = appointmentService.getAppointmentCountPerDoctor();
        if (counts.isEmpty()) {
            System.out.println("  No active appointments.");
        } else {
            counts.forEach((doc, count) -> System.out.println("  " + doc + ": " + count));
        }
    }

    private static void saveAllToCSV() {
        try {
            CSVUtil.saveDoctors(doctorService.getAllDoctors(), Constants.DOCTORS_CSV);
            CSVUtil.savePatients(patientService.getAllPatients(), Constants.PATIENTS_CSV);
            CSVUtil.saveAppointments(appointmentService.getAllAppointments(), Constants.APPOINTMENTS_CSV);
            System.out.println("Saved all data to " + Constants.DATA_DIR + "/");
        } catch (IOException e) {
            System.out.println("Failed to save CSV data: " + e.getMessage());
        }
    }

    private static void loadAllFromCSV() {
        try {
            doctorService.clearAll();
            patientService.clearAll();
            appointmentService.clearAll();

            List<Doctor> doctors = CSVUtil.loadDoctors(Constants.DOCTORS_CSV);
            for (Doctor d : doctors) {
                doctorService.registerLoadedDoctor(d);
            }
            List<Patient> patients = CSVUtil.loadPatients(Constants.PATIENTS_CSV);
            for (Patient p : patients) {
                patientService.registerLoadedPatient(p);
            }

            Map<String, Doctor> doctorMap = doctors.stream()
                    .collect(Collectors.toMap(Doctor::getId, d -> d));
            Map<String, Patient> patientMap = patients.stream()
                    .collect(Collectors.toMap(Patient::getId, p -> p));

            List<Appointment> appointments = CSVUtil.loadAppointments(
                    Constants.APPOINTMENTS_CSV, doctorMap, patientMap);
            for (Appointment a : appointments) {
                appointmentService.registerLoadedAppointment(a);
            }
            System.out.printf("Loaded %d doctors, %d patients, %d appointments from CSV.%n",
                    doctors.size(), patients.size(), appointments.size());
        } catch (IOException | InvalidDataException e) {
            System.out.println("Failed to load CSV data: " + e.getMessage());
        }
    }

    private static void seedSampleData() {
        try {
            doctorService.addDoctor("Dr. Aarav Mehta", 42, "9876543210", "aarav@meditrack.in",
                    Specialization.CARDIOLOGIST, 1200.0);
            doctorService.addDoctor("Dr. Priya Nair", 36, "9876543211", "priya@meditrack.in",
                    Specialization.GENERAL_PHYSICIAN, 500.0);
            doctorService.addDoctor("Dr. Kabir Sharma", 39, "9876543212", "kabir@meditrack.in",
                    Specialization.DERMATOLOGIST, 800.0);
            patientService.addPatient("Rohan Verma", 29, "9123456780", "rohan@example.com", "O+");
            patientService.addPatient("Ananya Rao", 34, "9123456781", "ananya@example.com", "A+");
        } catch (InvalidDataException e) {
            System.out.println("Seed data warning: " + e.getMessage());
        }
    }
}
