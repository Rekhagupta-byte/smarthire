package com.smarthire.exception;

/**
 * Thrown when an authenticated user attempts an action on a resource
 * they do not own or are not permitted to modify (IDOR protection).
 * Mapped to HTTP 403 Forbidden by GlobalExceptionHandler.
 */
public class UnauthorizedOperationException extends RuntimeException {

    public UnauthorizedOperationException(String message) {
        super(message);
    }
}
