package com.smarthire.enums;

/**
 * Supported employment arrangements for a job posting.
 * Values match the CHECK constraint on jobs.employment_type.
 */
public enum EmploymentType {
    FULL_TIME,
    PART_TIME,
    CONTRACT,
    INTERNSHIP,
    REMOTE
}
