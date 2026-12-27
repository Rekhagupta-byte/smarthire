package com.smarthire.dto.request;

import com.smarthire.enums.InterviewResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for submitting interview feedback and result.
 */
public class InterviewFeedbackRequest {

    @NotBlank(message = "Interview feedback is required")
    @Size(max = 3000, message = "Feedback must not exceed 3000 characters")
    private String feedback;

    @NotNull(message = "Interview result is required")
    private InterviewResult result;

    public InterviewFeedbackRequest() {
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public InterviewResult getResult() {
        return result;
    }

    public void setResult(InterviewResult result) {
        this.result = result;
    }
}
