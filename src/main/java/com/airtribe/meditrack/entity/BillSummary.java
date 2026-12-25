package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.util.DateUtil;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Immutable, thread-safe summary of a generated bill.
 */
public final class BillSummary {

    private final String billId;
    private final String appointmentId;
    private final String patientName;
    private final String doctorName;
    private final String billType;
    private final double baseAmount;
    private final double taxAmount;
    private final double totalAmount;
    private final LocalDateTime generatedAt;

    public BillSummary(String billId, String appointmentId, String patientName, String doctorName,
                       String billType, double baseAmount, double taxAmount, double totalAmount,
                       LocalDateTime generatedAt) {
        this.billId = billId;
        this.appointmentId = appointmentId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.billType = billType;
        this.baseAmount = baseAmount;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
        this.generatedAt = generatedAt == null ? LocalDateTime.now() : generatedAt;
    }

    public String getBillId() {
        return billId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getBillType() {
        return billType;
    }

    public double getBaseAmount() {
        return baseAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BillSummary)) return false;
        BillSummary that = (BillSummary) o;
        return Objects.equals(billId, that.billId)
                && Objects.equals(appointmentId, that.appointmentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(billId, appointmentId);
    }

    @Override
    public String toString() {
        return String.format(
                "BillSummary[billId=%s, appointmentId=%s, patient=%s, doctor=%s, type=%s, base=Rs.%.2f, tax=Rs.%.2f, total=Rs.%.2f, at=%s]",
                billId, appointmentId, patientName, doctorName, billType,
                baseAmount, taxAmount, totalAmount, DateUtil.formatTimestamp(generatedAt));
    }
}
