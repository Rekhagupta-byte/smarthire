package com.smarthire.enums;

/**
 * Represents the three user roles supported in SmartHire.
 * Values match the CHECK constraint on the MySQL users.role column.
 */
public enum Role {
    CANDIDATE,
    RECRUITER,
    ADMIN;

    /**
     * Returns the Spring Security GrantedAuthority string (e.g., "ROLE_CANDIDATE").
     * Spring Security's hasRole("CANDIDATE") automatically checks for the "ROLE_" prefix.
     */
    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
