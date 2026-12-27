package com.smarthire.enums;

/**
 * Lifecycle state of an interview record.
 * Values match the CHECK constraint on interviews.status.
 */
public enum InterviewStatus {
    SCHEDULED,
    RESCHEDULED,
    COMPLETED,
    CANCELLED;

    /**
     * Only active interviews can be rescheduled or cancelled.
     */
    public boolean isActive() {
        return this == SCHEDULED || this == RESCHEDULED;
    }
}
