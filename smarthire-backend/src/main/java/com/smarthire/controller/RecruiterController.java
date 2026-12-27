package com.smarthire.controller;

import com.smarthire.dto.request.CompanyRequest;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.CandidateProfileResponse;
import com.smarthire.dto.response.CompanyResponse;
import com.smarthire.dto.response.RecruiterStatsResponse;
import com.smarthire.service.RecruiterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for recruiter company setup, analytics, and viewing applicant profiles.
 */
@RestController
@RequestMapping("/api/v1/recruiters")
@PreAuthorize("hasRole('RECRUITER')")
@Tag(name = "Recruiters", description = "Recruiter company profile, metrics, and applicant view endpoints")
public class RecruiterController {

    private final RecruiterService recruiterService;

    public RecruiterController(RecruiterService recruiterService) {
        this.recruiterService = recruiterService;
    }

    @PostMapping("/company")
    @Operation(summary = "Create and link company profile")
    public ResponseEntity<ApiResponse<CompanyResponse>> createCompany(
            @Valid @RequestBody CompanyRequest request) {
        CompanyResponse company = recruiterService.createCompany(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Company profile created successfully", company));
    }

    @GetMapping("/company")
    @Operation(summary = "Get recruiter's company profile")
    public ResponseEntity<ApiResponse<CompanyResponse>> getMyCompany() {
        CompanyResponse company = recruiterService.getMyCompany();
        return ResponseEntity.ok(ApiResponse.success("Company profile fetched", company));
    }

    @PutMapping("/company")
    @Operation(summary = "Update recruiter's company profile")
    public ResponseEntity<ApiResponse<CompanyResponse>> updateMyCompany(
            @Valid @RequestBody CompanyRequest request) {
        CompanyResponse updated = recruiterService.updateMyCompany(request);
        return ResponseEntity.ok(ApiResponse.success("Company profile updated successfully", updated));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get recruitment statistics for dashboard")
    public ResponseEntity<ApiResponse<RecruiterStatsResponse>> getMyStats() {
        RecruiterStatsResponse stats = recruiterService.getMyStats();
        return ResponseEntity.ok(ApiResponse.success("Recruiter statistics fetched", stats));
    }

    @GetMapping("/candidates/{candidateId}")
    @Operation(summary = "View profile of a candidate who applied to your company")
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> getApplicantProfile(
            @PathVariable Long candidateId) {
        CandidateProfileResponse profile = recruiterService.getApplicantProfile(candidateId);
        return ResponseEntity.ok(ApiResponse.success("Applicant profile fetched", profile));
    }
}
