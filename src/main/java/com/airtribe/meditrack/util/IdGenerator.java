package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Thread-safe Singleton ID generator backed by AtomicInteger counters.
 */
public final class IdGenerator {

    private static volatile IdGenerator instance;

    private final AtomicInteger doctorSeq;
    private final AtomicInteger patientSeq;
    private final AtomicInteger appointmentSeq;
    private final AtomicInteger billSeq;

    // Static initialization block to log or prepare initial configuration
    static {
        // Eager class-load marker; instance itself is lazily initialized with double-checked locking
    }

    private IdGenerator() {
        this.doctorSeq = new AtomicInteger(100);
        this.patientSeq = new AtomicInteger(1000);
        this.appointmentSeq = new AtomicInteger(5000);
        this.billSeq = new AtomicInteger(9000);
    }

    public static IdGenerator getInstance() {
        if (instance == null) {
            synchronized (IdGenerator.class) {
                if (instance == null) {
                    instance = new IdGenerator();
                }
            }
        }
        return instance;
    }

    public String nextDoctorId() {
        return "DOC-" + doctorSeq.incrementAndGet();
    }

    public String nextPatientId() {
        return "PAT-" + patientSeq.incrementAndGet();
    }

    public String nextAppointmentId() {
        return "APT-" + appointmentSeq.incrementAndGet();
    }

    public String nextBillId() {
        return "BILL-" + billSeq.incrementAndGet();
    }

    /**
     * Advances sequence counters when loading persisted IDs from CSV so new IDs never collide.
     */
    public void syncCounter(String prefix, String existingId) {
        if (existingId == null || !existingId.startsWith(prefix + "-")) {
            return;
        }
        try {
            int numericPart = Integer.parseInt(existingId.substring(prefix.length() + 1));
            switch (prefix) {
                case "DOC":
                    doctorSeq.updateAndGet(cur -> Math.max(cur, numericPart));
                    break;
                case "PAT":
                    patientSeq.updateAndGet(cur -> Math.max(cur, numericPart));
                    break;
                case "APT":
                    appointmentSeq.updateAndGet(cur -> Math.max(cur, numericPart));
                    break;
                case "BILL":
                    billSeq.updateAndGet(cur -> Math.max(cur, numericPart));
                    break;
                default:
                    break;
            }
        } catch (NumberFormatException ignored) {
            // Non-numeric custom IDs do not affect sequence counters
        }
    }
}
