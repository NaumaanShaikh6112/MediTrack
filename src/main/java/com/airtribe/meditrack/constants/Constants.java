package com.airtribe.meditrack.constants;

/**
 * Application-wide constants and configuration values.
 */
public final class Constants {

    public static final String APP_NAME = "MediTrack — Clinic & Appointment Management System";
    public static final String APP_VERSION;

    public static final double TAX_RATE = 0.18; // 18% GST
    public static final double EMERGENCY_SURCHARGE_RATE = 0.25; // 25% surcharge
    public static final double FOLLOWUP_DISCOUNT_RATE = 0.20; // 20% discount

    public static final String DATA_DIR = "data";
    public static final String DOCTORS_CSV = DATA_DIR + "/doctors.csv";
    public static final String PATIENTS_CSV = DATA_DIR + "/patients.csv";
    public static final String APPOINTMENTS_CSV = DATA_DIR + "/appointments.csv";

    public static final String DATE_PATTERN = "yyyy-MM-dd";
    public static final String TIME_PATTERN = "HH:mm";

    public static final int MIN_AGE = 0;
    public static final int MAX_AGE = 130;

    // Static initialization block for configuration setup
    static {
        APP_VERSION = "1.0.0";
    }

    private Constants() {
        // Prevent instantiation
    }
}
