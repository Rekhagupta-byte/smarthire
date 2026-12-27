package com.smarthire.dto.request;

import jakarta.validation.constraints.NotNull;

/**
 * Request DTO used by Administrators to activate or suspend a user account.
 */
public class UserStatusUpdateRequest {

    @NotNull(message = "Active status flag is required")
    private Boolean active;

    public UserStatusUpdateRequest() {
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
