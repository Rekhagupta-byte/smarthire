package com.smarthire.controller;

import com.smarthire.dto.request.CandidateProfileUpdateRequest;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.CandidateProfileResponse;
import com.smarthire.dto.response.ResumeResponse;
import com.smarthire.service.CandidateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for candidate profile management and PDF resume upload/download.
 */
@RestController
@RequestMapping("/api/v1/candidates")
@Tag(name = "Candidates", description = "Candidate profile and PDF resume endpoints")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Get logged-in candidate profile")
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> getMyProfile() {
        CandidateProfileResponse profile = candidateService.getMyProfile();
        return ResponseEntity.ok(ApiResponse.success("Profile fetched successfully", profile));
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Update logged-in candidate profile")
    public ResponseEntity<ApiResponse<CandidateProfileResponse>> updateMyProfile(
            @Valid @RequestBody CandidateProfileUpdateRequest request) {
        CandidateProfileResponse updated = candidateService.updateMyProfile(request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", updated));
    }

    @PostMapping(value = "/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Upload or replace active PDF resume")
    public ResponseEntity<ApiResponse<ResumeResponse>> uploadResume(
            @RequestParam("file") MultipartFile file) {
        ResumeResponse resume = candidateService.uploadOrUpdateResume(file);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Resume uploaded successfully", resume));
    }

    @GetMapping("/resume")
    @PreAuthorize("hasRole('CANDIDATE')")
    @Operation(summary = "Get active resume metadata")
    public ResponseEntity<ApiResponse<ResumeResponse>> getMyActiveResume() {
        ResumeResponse resume = candidateService.getMyActiveResume();
        return ResponseEntity.ok(ApiResponse.success("Active resume fetched", resume));
    }

    @GetMapping("/resume/{resumeId}/download")
    @PreAuthorize("hasAnyRole('CANDIDATE', 'RECRUITER', 'ADMIN')")
    @Operation(summary = "Download a PDF resume (owner, hiring recruiter, or admin)")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long resumeId) {
        CandidateService.ResumeDownloadResult result = candidateService.downloadResume(resumeId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(result.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + result.originalFileName() + "\"")
                .body(result.resource());
    }
}
