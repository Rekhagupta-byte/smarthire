package com.smarthire.exception;

/**
 * Thrown when a client request violates business rules or contains invalid arguments
 * (e.g., applying after a job's deadline, invalid status transition, or non-PDF upload).
 * Mapped to HTTP 400 Bad Request by GlobalExceptionHandler.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
