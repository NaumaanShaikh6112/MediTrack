package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.exception.InvalidDataException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Date and time parsing/formatting helpers.
 */
public final class DateUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(Constants.DATE_PATTERN);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern(Constants.TIME_PATTERN);
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateUtil() {
    }

    public static LocalDate parseDate(String dateStr) throws InvalidDataException {
        Validator.validateNonEmpty(dateStr, "Date");
        try {
            return LocalDate.parse(dateStr.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new InvalidDataException(
                    "Invalid date '" + dateStr + "'. Expected format: " + Constants.DATE_PATTERN, e);
        }
    }

    public static LocalTime parseTime(String timeStr) throws InvalidDataException {
        Validator.validateNonEmpty(timeStr, "Time");
        try {
            return LocalTime.parse(timeStr.trim(), TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new InvalidDataException(
                    "Invalid time '" + timeStr + "'. Expected format: " + Constants.TIME_PATTERN, e);
        }
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FORMATTER);
    }

    public static String formatTimestamp(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(TIMESTAMP_FORMATTER);
    }
}
