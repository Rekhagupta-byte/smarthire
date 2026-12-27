package com.smarthire.dto.request;

import com.smarthire.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used by recruiters to advance or reject an application.
 */
public class ApplicationStatusUpdateRequest {

    @NotNull(message = "New status is required")
    private ApplicationStatus status;

    @Size(max = 500, message = "Remarks must not exceed 500 characters")
    private String remarks;

    public ApplicationStatusUpdateRequest() {
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
