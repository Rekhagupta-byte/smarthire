package com.smarthire.enums;

/**
 * Categories of in-app and email notifications triggered by SmartHire events.
 * Values match the CHECK constraint on notifications.type.
 */
public enum NotificationType {
    APPLICATION_SUBMITTED,
    STATUS_UPDATED,
    INTERVIEW_SCHEDULED,
    INTERVIEW_RESCHEDULED,
    INTERVIEW_CANCELLED
}
