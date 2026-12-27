package com.smarthire.enums;

/**
 * Delivery format of a scheduled interview.
 * Values match the CHECK constraint on interviews.interview_type.
 */
public enum InterviewType {
    ONLINE,
    IN_PERSON,
    PHONE
}
