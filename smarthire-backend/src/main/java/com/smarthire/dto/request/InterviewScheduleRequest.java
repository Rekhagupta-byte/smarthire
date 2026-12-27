package com.smarthire.dto.request;

import com.smarthire.enums.InterviewType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * Request DTO for scheduling a new interview for an application.
 */
public class InterviewScheduleRequest {

    @NotNull(message = "Application ID is required")
    private Long applicationId;

    @NotNull(message = "Interview date and time are required")
    @Future(message = "Interview must be scheduled in the future")
    private Instant scheduledAt;

    @Min(value = 15, message = "Interview duration must be at least 15 minutes")
    @Max(value = 480, message = "Interview duration cannot exceed 480 minutes")
    private int durationMinutes = 45;

    @NotNull(message = "Interview type is required")
    private InterviewType interviewType;

    @NotBlank(message = "Meeting details or venue address are required")
    @Size(max = 500, message = "Meeting details must not exceed 500 characters")
    private String meetingDetails;

    public InterviewScheduleRequest() {
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public Instant getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(Instant scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public InterviewType getInterviewType() {
        return interviewType;
    }

    public void setInterviewType(InterviewType interviewType) {
        this.interviewType = interviewType;
    }

    public String getMeetingDetails() {
        return meetingDetails;
    }

    public void setMeetingDetails(String meetingDetails) {
        this.meetingDetails = meetingDetails;
    }
}
