package com.smarthire.service;

/**
 * Abstraction for sending transactional emails (notifications and password resets).
 */
public interface EmailService {

    /**
     * Sends a plain-text email and returns true if delivery succeeded.
     */
    boolean sendEmail(String to, String subject, String body);
}
