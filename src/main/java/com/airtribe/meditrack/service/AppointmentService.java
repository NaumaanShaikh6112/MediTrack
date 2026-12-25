package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Appointment;
import com.airtribe.meditrack.entity.AppointmentStatus;
import com.airtribe.meditrack.entity.Bill;
import com.airtribe.meditrack.entity.BillSummary;
import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * Service layer for scheduling, cancelling, billing, and analyzing appointments.
 */
public class AppointmentService {

    private final DataStore<Appointment> appointmentStore = new DataStore<>();
    private final List<Consumer<String>> reminderObservers = new ArrayList<>();

    public void addObserver(Consumer<String> observer) {
        if (observer != null) {
            reminderObservers.add(observer);
        }
    }

    private void notifyObservers(String eventMessage) {
        for (Consumer<String> observer : reminderObservers) {
            observer.accept(eventMessage);
        }
    }

    public Appointment bookAppointment(Doctor doctor, Patient patient, LocalDate date,
                                       String timeSlot, String notes) throws InvalidDataException {
        if (doctor == null || patient == null) {
            throw new InvalidDataException("Both doctor and patient are required to book an appointment.");
        }
        boolean slotTaken = appointmentStore.getAll().stream()
                .anyMatch(a -> a.getDoctor().getId().equals(doctor.getId())
                        && a.getDate().equals(date)
                        && a.getTimeSlot().equals(timeSlot)
                        && a.getStatus() != AppointmentStatus.CANCELLED);
        if (slotTaken) {
            throw new InvalidDataException(
                    "Slot " + timeSlot + " on " + date + " is already booked for " + doctor.getName());
        }

        String id = IdGenerator.getInstance().nextAppointmentId();
        Appointment appointment = new Appointment(
                id, doctor, patient, date, timeSlot, AppointmentStatus.CONFIRMED, notes);
        appointmentStore.add(appointment);
        notifyObservers("[Reminder] Appointment " + id + " CONFIRMED for "
                + patient.getName() + " with " + doctor.getName() + " on " + date + " at " + timeSlot);
        return appointment;
    }

    public void registerLoadedAppointment(Appointment appointment) throws InvalidDataException {
        appointmentStore.add(appointment);
    }

    public Appointment getAppointmentById(String id) throws AppointmentNotFoundException {
        return appointmentStore.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment not found with ID: " + id));
    }

    public List<Appointment> getAllAppointments() {
        return appointmentStore.getAll();
    }

    public Appointment cancelAppointment(String id)
            throws AppointmentNotFoundException, InvalidDataException {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(AppointmentStatus.CANCELLED);
        notifyObservers("[Reminder] Appointment " + id + " has been CANCELLED.");
        return appointment;
    }

    public Appointment updateStatus(String id, AppointmentStatus newStatus)
            throws AppointmentNotFoundException, InvalidDataException {
        Appointment appointment = getAppointmentById(id);
        appointment.setStatus(newStatus);
        return appointment;
    }

    public BillSummary generateBill(String appointmentId, Bill.BillType billType)
            throws AppointmentNotFoundException, InvalidDataException {
        Appointment appointment = getAppointmentById(appointmentId);
        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new InvalidDataException("Cannot generate bill for a cancelled appointment: " + appointmentId);
        }
        String billId = IdGenerator.getInstance().nextBillId();
        Payable payable = Bill.create(billId, appointment, billType); // Dynamic dispatch via Payable
        return payable.generateBill();
    }

    public Map<String, Long> getAppointmentCountPerDoctor() {
        return appointmentStore.getAll().stream()
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED)
                .collect(Collectors.groupingBy(
                        a -> a.getDoctor().getId() + " (" + a.getDoctor().getName() + ")",
                        Collectors.counting()
                ));
    }

    public void clearAll() {
        appointmentStore.clear();
    }
}
