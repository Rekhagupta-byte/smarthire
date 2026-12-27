package com.smarthire.controller;

import com.smarthire.dto.request.InterviewFeedbackRequest;
import com.smarthire.dto.request.InterviewRescheduleRequest;
import com.smarthire.dto.request.InterviewScheduleRequest;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.InterviewResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.enums.InterviewStatus;
import com.smarthire.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for interview scheduling, rescheduling, cancellation, and feedback.
 */
@RestController
@RequestMapping("/api/v1/interviews")
@Tag(name = "Interviews", description = "Interview management endpoints for recruiters and candidates")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Schedule an interview for a shortlisted application")
    public ResponseEntity<ApiResponse<InterviewResponse>> scheduleInterview(
            @Valid @RequestBody InterviewScheduleRequest request) {
        InterviewResponse interview = interviewService.scheduleInterview(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Interview scheduled successfully", interview));
    }

    @PutMapping("/{interviewId}/reschedule")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Reschedule an active interview")
    public ResponseEntity<ApiResponse<InterviewResponse>> rescheduleInterview(
            @PathVariable Long interviewId,
            @Valid @RequestBody InterviewRescheduleRequest request) {
        InterviewResponse updated = interviewService.rescheduleInterview(interviewId, request);
        return ResponseEntity.ok(ApiResponse.success("Interview rescheduled successfully", updated));
    }

    @PatchMapping("/{interviewId}/cancel")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Cancel a scheduled interview")
    public ResponseEntity<ApiResponse<InterviewResponse>> cancelInterview(
            @PathVariable Long interviewId,
            @RequestParam(required = false) String reason) {
        InterviewResponse cancelled = interviewService.cancelInterview(interviewId, reason);
        return ResponseEntity.ok(ApiResponse.success("Interview cancelled successfully", cancelled));
    }

    @PatchMapping("/{interviewId}/feedback")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Add feedback and mark interview result")
    public ResponseEntity<ApiResponse<InterviewResponse>> submitFeedback(
            @PathVariable Long interviewId,
            @Valid @RequestBody InterviewFeedbackRequest request) {
        InterviewResponse updated = interviewService.submitFeedback(interviewId, request);
        return ResponseEntity.ok(ApiResponse.success("Interview feedback submitted", updated));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "View logged-in candidate's scheduled interviews")
    public ResponseEntity<ApiResponse<PagedResponse<InterviewResponse>>> getMyCandidateInterviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<InterviewResponse> interviews =
                interviewService.getMyCandidateInterviews(page, size);
        return ResponseEntity.ok(ApiResponse.success("Candidate interviews fetched", interviews));
    }

    @GetMapping("/recruiter")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "View interviews scheduled by the logged-in recruiter")
    public ResponseEntity<ApiResponse<PagedResponse<InterviewResponse>>> getMyRecruiterInterviews(
            @RequestParam(required = false) InterviewStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<InterviewResponse> interviews =
                interviewService.getMyRecruiterInterviews(status, page, size);
        return ResponseEntity.ok(ApiResponse.success("Recruiter interviews fetched", interviews));
    }
}
