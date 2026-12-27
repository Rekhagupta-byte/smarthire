package com.smarthire.enums;

/**
 * Represents every stage of a candidate's job application lifecycle.
 * Core pipeline:
 * APPLIED -> UNDER_REVIEW -> SHORTLISTED -> INTERVIEW_SCHEDULED -> SELECTED / REJECTED
 * Candidates may also move an active application to WITHDRAWN.
 */
public enum ApplicationStatus {
    APPLIED,
    UNDER_REVIEW,
    SHORTLISTED,
    INTERVIEW_SCHEDULED,
    SELECTED,
    REJECTED,
    WITHDRAWN;

    /**
     * Terminal statuses cannot transition to any further stage and cannot be withdrawn.
     */
    public boolean isTerminal() {
        return this == SELECTED || this == REJECTED || this == WITHDRAWN;
    }
}
