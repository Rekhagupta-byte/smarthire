package com.smarthire.controller;

import com.smarthire.dto.request.JobRequest;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.JobResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.enums.EmploymentType;
import com.smarthire.enums.JobStatus;
import com.smarthire.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * REST controller for public job search and recruiter job posting lifecycle.
 */
@RestController
@RequestMapping("/api/v1/jobs")
@Tag(name = "Jobs", description = "Public job search and recruiter job management endpoints")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    @Operation(summary = "Search, filter, sort, and paginate open jobs")
    public ResponseEntity<ApiResponse<PagedResponse<JobResponse>>> searchOpenJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) EmploymentType employmentType,
            @RequestParam(required = false) Integer experience,
            @RequestParam(required = false) BigDecimal minSalary,
            @RequestParam(required = false) String skill,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "postedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(size, 1), 100);
        PagedResponse<JobResponse> jobs = jobService.searchOpenJobs(
                keyword, location, employmentType, experience, minSalary, skill,
                safePage, safeSize, sortBy, sortDir);
        return ResponseEntity.ok(ApiResponse.success("Jobs fetched successfully", jobs));
    }

    @GetMapping("/{jobId}")
    @Operation(summary = "Get single job details by ID")
    public ResponseEntity<ApiResponse<JobResponse>> getJobById(@PathVariable Long jobId) {
        JobResponse job = jobService.getJobById(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job details fetched", job));
    }

    @GetMapping("/recruiter/my-jobs")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "List jobs posted by the logged-in recruiter")
    public ResponseEntity<ApiResponse<PagedResponse<JobResponse>>> getMyPostedJobs(
            @RequestParam(required = false) JobStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(size, 1), 100);
        PagedResponse<JobResponse> jobs = jobService.getMyPostedJobs(status, safePage, safeSize);
        return ResponseEntity.ok(ApiResponse.success("Recruiter jobs fetched", jobs));
    }

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Create a new job posting")
    public ResponseEntity<ApiResponse<JobResponse>> createJob(
            @Valid @RequestBody JobRequest request) {
        JobResponse created = jobService.createJob(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Job created successfully", created));
    }

    @PutMapping("/{jobId}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Update an existing job posting")
    public ResponseEntity<ApiResponse<JobResponse>> updateJob(
            @PathVariable Long jobId,
            @Valid @RequestBody JobRequest request) {
        JobResponse updated = jobService.updateJob(jobId, request);
        return ResponseEntity.ok(ApiResponse.success("Job updated successfully", updated));
    }

    @PatchMapping("/{jobId}/close")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Close a job posting to stop accepting applications")
    public ResponseEntity<ApiResponse<JobResponse>> closeJob(@PathVariable Long jobId) {
        JobResponse closed = jobService.closeJob(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job closed successfully", closed));
    }

    @DeleteMapping("/{jobId}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Delete a job posting (only permitted if no applications exist)")
    public ResponseEntity<ApiResponse<Void>> deleteJob(@PathVariable Long jobId) {
        jobService.deleteJob(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job deleted successfully"));
    }
}
