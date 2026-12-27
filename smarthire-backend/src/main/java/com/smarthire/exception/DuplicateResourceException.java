package com.smarthire.exception;

/**
 * Thrown when an operation attempts to create a duplicate record
 * (e.g., duplicate email, duplicate company name, or applying twice to the same job).
 * Mapped to HTTP 409 Conflict by GlobalExceptionHandler.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
