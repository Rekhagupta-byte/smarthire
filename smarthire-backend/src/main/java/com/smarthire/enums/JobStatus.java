package com.smarthire.enums;

/**
 * Lifecycle status of a job posting.
 * OPEN    - Accepting applications until application_deadline.
 * CLOSED  - Manually closed by the recruiter or administrator.
 * EXPIRED - Application deadline has passed.
 */
public enum JobStatus {
    OPEN,
    CLOSED,
    EXPIRED;

    /**
     * Checks whether candidates can currently apply to a job in this status.
     */
    public boolean isAcceptingApplications() {
        return this == OPEN;
    }
}
