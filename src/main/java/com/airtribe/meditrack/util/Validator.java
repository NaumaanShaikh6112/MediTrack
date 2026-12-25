package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.util.regex.Pattern;

/**
 * Centralized validation utility for all entity and input fields.
 */
public final class Validator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^(\\+?\\d{1,3}[- ]?)?\\d{10}$");

    private Validator() {
    }

    public static void validateNonEmpty(String value, String fieldName) throws InvalidDataException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(fieldName + " cannot be null or empty.");
        }
    }

    public static void validateNotNull(Object value, String fieldName) throws InvalidDataException {
        if (value == null) {
            throw new InvalidDataException(fieldName + " cannot be null.");
        }
    }

    public static void validateAge(int age) throws InvalidDataException {
        if (age < Constants.MIN_AGE || age > Constants.MAX_AGE) {
            throw new InvalidDataException(
                    "Age must be between " + Constants.MIN_AGE + " and " + Constants.MAX_AGE + ", got: " + age);
        }
    }

    public static void validatePhone(String phone) throws InvalidDataException {
        validateNonEmpty(phone, "Phone");
        if (!PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new InvalidDataException("Invalid phone number format: " + phone);
        }
    }

    public static void validateEmail(String email) throws InvalidDataException {
        validateNonEmpty(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new InvalidDataException("Invalid email format: " + email);
        }
    }

    public static void validatePositiveAmount(double amount, String fieldName) throws InvalidDataException {
        if (amount < 0) {
            throw new InvalidDataException(fieldName + " cannot be negative: " + amount);
        }
    }
}
