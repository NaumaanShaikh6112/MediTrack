package com.airtribe.meditrack.test;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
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
import com.airtribe.meditrack.util.IdGenerator;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Manual Core Java test suite (no external test frameworks).
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("       MediTrack — Manual TestRunner Suite");
        System.out.println("====================================================");

        runTest("1. Singleton IdGenerator", TestRunner::testSingletonIdGenerator);
        runTest("2. Doctor & Patient CRUD + Overloaded Search", TestRunner::testCrudAndOverloadedSearch);
        runTest("3. Validation & Custom Exceptions", TestRunner::testValidationAndExceptions);
        runTest("4. Deep Cloning vs Shallow Cloning", TestRunner::testDeepVsShallowCloning);
        runTest("5. Immutable BillSummary", TestRunner::testImmutableBillSummary);
        runTest("6. Appointments, Factory/Strategy Billing & Polymorphism", TestRunner::testAppointmentsAndBilling);
        runTest("7. CSV Save & Load Persistence", TestRunner::testCsvSaveAndLoad);
        runTest("8. Java Streams Analytics", TestRunner::testStreamsAnalytics);
        runTest("9. AIHelper Recommendations & Slot Suggestions", TestRunner::testAIHelper);

        System.out.println("====================================================");
        System.out.printf("SUMMARY: %d passed, %d failed (Total: %d)%n",
                passed, failed, passed + failed);
        System.out.println("====================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runTest(String name, RunnableTest test) {
        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("[FAIL] " + name + " -> " + t.getMessage());
            t.printStackTrace(System.out);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static void testSingletonIdGenerator() {
        IdGenerator g1 = IdGenerator.getInstance();
        IdGenerator g2 = IdGenerator.getInstance();
        assertTrue(g1 == g2, "IdGenerator must return the same Singleton instance");
        String id1 = g1.nextDoctorId();
        String id2 = g2.nextDoctorId();
        assertTrue(!id1.equals(id2), "Sequential IDs must be unique");
    }

    private static void testCrudAndOverloadedSearch() throws InvalidDataException {
        DoctorService ds = new DoctorService();
        PatientService ps = new PatientService();

        Doctor doc = ds.addDoctor("Dr. Neha Kapoor", 40, "9876500001", "neha@clinic.in",
                Specialization.PEDIATRICIAN, 700.0);
        assertEquals(1, ds.getAllDoctors().size(), "Doctor count should be 1");
        assertTrue(ds.updateDoctorFee(doc.getId(), 750.0), "Fee update should succeed");
        assertEquals(750.0, ds.getDoctorById(doc.getId()).orElseThrow().getConsultationFee(), "Updated fee mismatch");

        Patient p1 = ps.addPatient("Vikram Joshi", 28, "9811112222", "vikram@mail.com", "B+");
        ps.addPatient("Meera Joshi", 28, "9811113333", "meera@mail.com", "O-");
        assertEquals(2, ps.searchPatient(28).size(), "Overloaded search by age should find 2 patients");
        assertEquals(1, ps.searchPatient("Vikram", 28).size(), "Overloaded search by name+age should find 1");
        assertTrue(ps.updatePatientPhone(p1.getId(), "9999988888"), "Phone update should succeed");
        assertTrue(ps.deletePatient(p1.getId()), "Delete patient should succeed");
        assertEquals(1, ps.getAllPatients().size(), "Remaining patient count should be 1");
    }

    private static void testValidationAndExceptions() {
        DoctorService ds = new DoctorService();
        boolean caughtInvalidAge = false;
        try {
            ds.addDoctor("Bad Age", 200, "9876543210", "a@b.com", Specialization.CARDIOLOGIST, 500.0);
        } catch (InvalidDataException e) {
            caughtInvalidAge = true;
        }
        assertTrue(caughtInvalidAge, "Age 200 must throw InvalidDataException");

        boolean caughtInvalidEmail = false;
        try {
            ds.addDoctor("Bad Email", 35, "9876543210", "not-an-email", Specialization.CARDIOLOGIST, 500.0);
        } catch (InvalidDataException e) {
            caughtInvalidEmail = true;
        }
        assertTrue(caughtInvalidEmail, "Invalid email must throw InvalidDataException");

        AppointmentService as = new AppointmentService();
        boolean caughtNotFound = false;
        try {
            as.getAppointmentById("APT-999999");
        } catch (AppointmentNotFoundException e) {
            caughtNotFound = true;
        }
        assertTrue(caughtNotFound, "Missing appointment must throw AppointmentNotFoundException");
    }

    private static void testDeepVsShallowCloning() throws InvalidDataException {
        Patient original = new Patient("PAT-901", "Sara Khan", 30, "9876543210", "sara@mail.com", "AB+");
        original.addMedicalHistoryNote("Asthma");

        // Shallow copy shares the medicalHistory list reference
        Patient shallow = original.shallowCopy();
        // Deep copy creates an independent medicalHistory list
        Patient deep = original.clone();

        original.addMedicalHistoryNote("Vitamin D Deficiency");

        assertEquals(2, shallow.getMedicalHistory().size(), "Shallow copy reflects original list mutation");
        assertEquals(1, deep.getMedicalHistory().size(), "Deep copy remains isolated from original mutation");

        Doctor doc = new Doctor("DOC-901", "Dr. Raj", 45, "9876543210", "raj@clinic.in",
                Specialization.ORTHOPEDIC, 1000.0);
        Appointment apt = new Appointment("APT-901", doc, original, LocalDate.now(), "10:00",
                AppointmentStatus.CONFIRMED, "Knee check");
        Appointment aptClone = apt.clone();
        aptClone.getPatient().addMedicalHistoryNote("Clone-only note");
        assertEquals(2, apt.getPatient().getMedicalHistory().size(),
                "Original appointment patient history must not change when clone is mutated");
    }

    private static void testImmutableBillSummary() {
        Class<BillSummary> clazz = BillSummary.class;
        assertTrue(Modifier.isFinal(clazz.getModifiers()), "BillSummary class must be final");
        for (Field field : clazz.getDeclaredFields()) {
            assertTrue(Modifier.isFinal(field.getModifiers()),
                    "All BillSummary fields must be final: " + field.getName());
        }
        boolean hasSetter = false;
        for (var method : clazz.getDeclaredMethods()) {
            if (method.getName().startsWith("set")) {
                hasSetter = true;
            }
        }
        assertTrue(!hasSetter, "BillSummary must have no setter methods");
    }

    private static void testAppointmentsAndBilling()
            throws InvalidDataException, AppointmentNotFoundException {
        DoctorService ds = new DoctorService();
        PatientService ps = new PatientService();
        AppointmentService as = new AppointmentService();

        Doctor doc = ds.addDoctor("Dr. Alok", 50, "9876543210", "alok@clinic.in",
                Specialization.CARDIOLOGIST, 1000.0);
        Patient pat = ps.addPatient("Kiran", 41, "9876543211", "kiran@mail.com", "O+");

        LocalDate today = LocalDate.now();
        Appointment apt = as.bookAppointment(doc, pat, today, "10:00", "Routine ECG");
        assertEquals(AppointmentStatus.CONFIRMED, apt.getStatus(), "Booked appointment must be CONFIRMED");

        BillSummary standard = as.generateBill(apt.getId(), Bill.BillType.STANDARD);
        assertEquals(1000.0, standard.getBaseAmount(), "Standard base fee");
        assertEquals(180.0, standard.getTaxAmount(), "18% tax on 1000");
        assertEquals(1180.0, standard.getTotalAmount(), "Total standard bill");

        BillSummary emergency = as.generateBill(apt.getId(), Bill.BillType.EMERGENCY);
        assertEquals(1250.0, emergency.getBaseAmount(), "Emergency 25% surcharge base");
        assertEquals(1475.0, emergency.getTotalAmount(), "Emergency total with 18% tax");

        BillSummary followUp = as.generateBill(apt.getId(), Bill.BillType.FOLLOW_UP);
        assertEquals(800.0, followUp.getBaseAmount(), "Follow-up 20% discount base");
        assertEquals(944.0, followUp.getTotalAmount(), "Follow-up total with 18% tax");

        as.cancelAppointment(apt.getId());
        assertEquals(AppointmentStatus.CANCELLED, apt.getStatus(), "Cancelled status check");
    }

    private static void testCsvSaveAndLoad() throws Exception {
        String testDir = "data/test_run";
        String docFile = testDir + "/doctors.csv";
        String patFile = testDir + "/patients.csv";
        String aptFile = testDir + "/appointments.csv";

        DoctorService ds = new DoctorService();
        PatientService ps = new PatientService();
        AppointmentService as = new AppointmentService();

        Doctor d = ds.addDoctor("Dr. CSV", 38, "9876543210", "csv@clinic.in",
                Specialization.NEUROLOGIST, 1500.0);
        Patient p = ps.addPatient("Pat CSV", 25, "9876543211", "pat@mail.com", "A+");
        p.addMedicalHistoryNote("Migraine");
        as.bookAppointment(d, p, LocalDate.of(2026, 12, 30), "11:00", "Follow up");

        CSVUtil.saveDoctors(ds.getAllDoctors(), docFile);
        CSVUtil.savePatients(ps.getAllPatients(), patFile);
        CSVUtil.saveAppointments(as.getAllAppointments(), aptFile);

        List<Doctor> loadedDocs = CSVUtil.loadDoctors(docFile);
        List<Patient> loadedPats = CSVUtil.loadPatients(patFile);
        List<Appointment> loadedApts = CSVUtil.loadAppointments(
                aptFile,
                Map.of(loadedDocs.get(0).getId(), loadedDocs.get(0)),
                Map.of(loadedPats.get(0).getId(), loadedPats.get(0))
        );

        assertEquals(1, loadedDocs.size(), "Loaded doctors count");
        assertEquals(1, loadedPats.size(), "Loaded patients count");
        assertEquals(1, loadedApts.size(), "Loaded appointments count");
        assertEquals("Migraine", loadedPats.get(0).getMedicalHistory().get(0), "Loaded history preserved");

        // Cleanup temporary test CSV files
        new File(aptFile).delete();
        new File(patFile).delete();
        new File(docFile).delete();
        new File(testDir).delete();
    }

    private static void testStreamsAnalytics() throws InvalidDataException {
        DoctorService ds = new DoctorService();
        PatientService ps = new PatientService();
        AppointmentService as = new AppointmentService();

        Doctor d1 = ds.addDoctor("Dr. A", 40, "9876543210", "a@clinic.in", Specialization.CARDIOLOGIST, 1000.0);
        Doctor d2 = ds.addDoctor("Dr. B", 35, "9876543211", "b@clinic.in", Specialization.DERMATOLOGIST, 600.0);
        Patient p = ps.addPatient("P1", 22, "9876543212", "p1@mail.com", "O+");

        assertEquals(800.0, ds.getAverageConsultationFee(), "Average fee should be 800.0");
        assertEquals(1, ds.filterBySpecialization(Specialization.CARDIOLOGIST).size(), "Filter by specialization");

        as.bookAppointment(d1, p, LocalDate.now(), "09:00", "Checkup 1");
        as.bookAppointment(d1, p, LocalDate.now(), "10:00", "Checkup 2");
        as.bookAppointment(d2, p, LocalDate.now(), "11:00", "Skin check");

        Map<String, Long> counts = as.getAppointmentCountPerDoctor();
        assertEquals(2L, counts.get(d1.getId() + " (Dr. A)"), "Dr. A should have 2 appointments");
        assertEquals(1L, counts.get(d2.getId() + " (Dr. B)"), "Dr. B should have 1 appointment");
    }

    private static void testAIHelper() throws InvalidDataException {
        assertEquals(Specialization.CARDIOLOGIST,
                AIHelper.recommendSpecialization("Patient has chest pain and high BP"),
                "Chest pain should recommend Cardiologist");
        assertEquals(Specialization.DERMATOLOGIST,
                AIHelper.recommendSpecialization("Skin rash and itching"),
                "Skin rash should recommend Dermatologist");
        assertEquals(Specialization.GENERAL_PHYSICIAN,
                AIHelper.recommendSpecialization("Mild cold"),
                "General symptoms should recommend General Physician");

        DoctorService ds = new DoctorService();
        PatientService ps = new PatientService();
        AppointmentService as = new AppointmentService();
        Doctor doc = ds.addDoctor("Dr. Slot", 37, "9876543210", "slot@clinic.in",
                Specialization.GENERAL_PHYSICIAN, 500.0);
        Patient pat = ps.addPatient("Pat Slot", 30, "9876543211", "pslot@mail.com", "B+");

        LocalDate date = LocalDate.of(2026, 12, 31);
        as.bookAppointment(doc, pat, date, "09:00", "Morning");
        List<String> openSlots = AIHelper.suggestAvailableSlots(doc, date, as.getAllAppointments());
        assertTrue(!openSlots.contains("09:00"), "Booked slot 09:00 must not be suggested");
        assertTrue(openSlots.contains("10:00"), "Unbooked slot 10:00 must be suggested");
    }

    @FunctionalInterface
    private interface RunnableTest {
        void run() throws Exception;
    }
}
