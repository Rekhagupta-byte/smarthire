package com.smarthire.enums;

/**
 * Outcome recorded by the recruiter after an interview completes.
 * Values match the CHECK constraint on interviews.result.
 */
public enum InterviewResult {
    PENDING,
    PASSED,
    FAILED
}
