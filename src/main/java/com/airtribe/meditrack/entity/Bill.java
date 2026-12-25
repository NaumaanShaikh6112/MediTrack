package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.util.Validator;

/**
 * Represents a medical bill for an appointment.
 * Demonstrates Factory Pattern (Bill.create), Strategy Pattern (BillingStrategy),
 * and Polymorphism (overridden generateBill() in specialized bill subclasses).
 */
public class Bill extends MedicalEntity implements Payable {

    public enum BillType {
        STANDARD,
        EMERGENCY,
        FOLLOW_UP
    }

    @FunctionalInterface
    public interface BillingStrategy {
        double computeBaseAmount(double doctorFee);
    }

    private final Appointment appointment;
    private final BillType billType;
    private final BillingStrategy billingStrategy;

    public Bill(String id, Appointment appointment, BillType billType, BillingStrategy billingStrategy)
            throws InvalidDataException {
        super(id);
        Validator.validateNotNull(appointment, "Appointment");
        Validator.validateNotNull(billType, "Bill type");
        Validator.validateNotNull(billingStrategy, "Billing strategy");
        this.appointment = appointment;
        this.billType = billType;
        this.billingStrategy = billingStrategy;
    }

    /**
     * Factory method creating the appropriate Bill subtype for the requested BillType.
     */
    public static Bill create(String billId, Appointment appointment, BillType type) throws InvalidDataException {
        Validator.validateNotNull(type, "Bill type");
        switch (type) {
            case EMERGENCY:
                return new EmergencyBill(billId, appointment);
            case FOLLOW_UP:
                return new FollowUpBill(billId, appointment);
            case STANDARD:
            default:
                return new Bill(billId, appointment, BillType.STANDARD, fee -> fee);
        }
    }

    @Override
    public String getEntityType() {
        return "Bill";
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public BillType getBillType() {
        return billType;
    }

    @Override
    public BillSummary generateBill() {
        double base = round2(billingStrategy.computeBaseAmount(appointment.getDoctor().getConsultationFee()));
        double tax = calculateTax(base);
        double total = round2(base + tax);
        return new BillSummary(
                getId(),
                appointment.getId(),
                appointment.getPatient().getName(),
                appointment.getDoctor().getName(),
                billType.name(),
                base,
                tax,
                total,
                getCreatedAt()
        );
    }

    protected static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        return generateBill().toString();
    }

    /**
     * Emergency bill applying a 25% surcharge before tax.
     */
    public static class EmergencyBill extends Bill {
        public EmergencyBill(String id, Appointment appointment) throws InvalidDataException {
            super(id, appointment, BillType.EMERGENCY,
                    fee -> fee * (1.0 + Constants.EMERGENCY_SURCHARGE_RATE));
        }

        @Override
        public BillSummary generateBill() {
            return super.generateBill();
        }
    }

    /**
     * Follow-up bill applying a 20% discount before tax.
     */
    public static class FollowUpBill extends Bill {
        public FollowUpBill(String id, Appointment appointment) throws InvalidDataException {
            super(id, appointment, BillType.FOLLOW_UP,
                    fee -> fee * (1.0 - Constants.FOLLOWUP_DISCOUNT_RATE));
        }

        @Override
        public BillSummary generateBill() {
            return super.generateBill();
        }
    }
}
