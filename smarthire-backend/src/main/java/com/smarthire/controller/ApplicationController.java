package com.smarthire.controller;

import com.smarthire.dto.request.ApplicationRequest;
import com.smarthire.dto.request.ApplicationStatusUpdateRequest;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.ApplicationHistoryResponse;
import com.smarthire.dto.response.ApplicationResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.enums.ApplicationStatus;
import com.smarthire.service.ApplicationService;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for job application submission, tracking, withdrawal, and stage transitions.
 */
@RestController
@RequestMapping("/api/v1/applications")
@Tag(name = "Applications", description = "Job application lifecycle and status history endpoints")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Apply for an open job")
    public ResponseEntity<ApiResponse<ApplicationResponse>> applyForJob(
            @Valid @RequestBody ApplicationRequest request) {
        ApplicationResponse application = applicationService.applyForJob(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Application submitted successfully", application));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Get logged-in candidate's applied jobs")
    public ResponseEntity<ApiResponse<PagedResponse<ApplicationResponse>>> getMyApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<ApplicationResponse> apps = applicationService.getMyApplications(page, size);
        return ResponseEntity.ok(ApiResponse.success("Applications fetched successfully", apps));
    }

    @PatchMapping("/{applicationId}/withdraw")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Withdraw an active application")
    public ResponseEntity<ApiResponse<ApplicationResponse>> withdrawApplication(
            @PathVariable Long applicationId) {
        ApplicationResponse updated = applicationService.withdrawApplication(applicationId);
        return ResponseEntity.ok(ApiResponse.success("Application withdrawn successfully", updated));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "List applicants for a specific job owned by recruiter's company")
    public ResponseEntity<ApiResponse<PagedResponse<ApplicationResponse>>> getApplicationsForJob(
            @PathVariable Long jobId,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagedResponse<ApplicationResponse> apps =
                applicationService.getApplicationsForJob(jobId, status, page, size);
        return ResponseEntity.ok(ApiResponse.success("Job applications fetched", apps));
    }

    @PatchMapping("/{applicationId}/status")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Move application to next recruitment stage or reject")
    public ResponseEntity<ApiResponse<ApplicationResponse>> updateApplicationStatus(
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        ApplicationResponse updated =
                applicationService.updateApplicationStatus(applicationId, request);
        return ResponseEntity.ok(ApiResponse.success("Application status updated", updated));
    }

    @GetMapping("/{applicationId}/history")
    @PreAuthorize("hasAnyRole('CANDIDATE', 'RECRUITER', 'ADMIN')")
    @Operation(summary = "View chronological status transition history for an application")
    public ResponseEntity<ApiResponse<List<ApplicationHistoryResponse>>> getApplicationHistory(
            @PathVariable Long applicationId) {
        List<ApplicationHistoryResponse> history = applicationService.getApplicationHistory(applicationId);
        return ResponseEntity.ok(ApiResponse.success("Application history fetched", history));
    }
}
