package com.smarthire.service.impl;

import com.smarthire.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * SMTP email implementation backed by Spring's JavaMailSender.
 * Can be toggled off via app.mail.enabled=false during local development.
 */
@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;
    private final boolean mailEnabled;
    private final String fromAddress;

    public EmailServiceImpl(
            JavaMailSender mailSender,
            @Value("${app.mail.enabled:false}") boolean mailEnabled,
            @Value("${app.mail.from:noreply@smarthire.local}") String fromAddress) {
        this.mailSender = mailSender;
        this.mailEnabled = mailEnabled;
        this.fromAddress = fromAddress;
    }

    @Override
    public boolean sendEmail(String to, String subject, String body) {
        if (!mailEnabled) {
            log.info("Email delivery disabled (app.mail.enabled=false). Skipped email to {} with subject '{}'",
                    to, subject);
            return false;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent successfully to {} with subject '{}'", to, subject);
            return true;
        } catch (MailException ex) {
            log.error("Failed to send email to {} with subject '{}': {}", to, subject, ex.getMessage());
            return false;
        }
    }
}
