package com.airtribe.meditrack.exception;

/**
 * Thrown when input or persisted data fails validation rules.
 */
public class InvalidDataException extends Exception {

    public InvalidDataException(String message) {
        super(message);
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
