package com.smarthire.controller;

import com.smarthire.dto.request.UserStatusUpdateRequest;
import com.smarthire.dto.response.AdminDashboardStatsResponse;
import com.smarthire.dto.response.ApiResponse;
import com.smarthire.dto.response.ApplicationResponse;
import com.smarthire.dto.response.CompanyResponse;
import com.smarthire.dto.response.JobResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.dto.response.UserSummaryResponse;
import com.smarthire.enums.ApplicationStatus;
import com.smarthire.enums.JobStatus;
import com.smarthire.enums.Role;
import com.smarthire.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller restricted to Administrators for platform-wide analytics and moderation.
 */
@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administrator", description = "Admin dashboard, user moderation, and platform monitoring")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get platform-wide user, job, and application statistics")
    public ResponseEntity<ApiResponse<AdminDashboardStatsResponse>> getDashboardStats() {
        AdminDashboardStatsResponse stats = adminService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success("Admin dashboard statistics fetched", stats));
    }

    @GetMapping("/users")
    @Operation(summary = "List registered users with optional role and status filters")
    public ResponseEntity<ApiResponse<PagedResponse<UserSummaryResponse>>> getAllUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        PagedResponse<UserSummaryResponse> users = adminService.getAllUsers(role, active, page, size);
        return ResponseEntity.ok(ApiResponse.success("Users fetched", users));
    }

    @PatchMapping("/users/{userId}/status")
    @Operation(summary = "Suspend or activate a user account")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> updateUserStatus(
            @PathVariable Long userId,
            @Valid @RequestBody UserStatusUpdateRequest request) {
        UserSummaryResponse updated = adminService.updateUserStatus(userId, request.getActive());
        return ResponseEntity.ok(ApiResponse.success("User status updated", updated));
    }

    @GetMapping("/companies")
    @Operation(summary = "List all registered companies")
    public ResponseEntity<ApiResponse<PagedResponse<CompanyResponse>>> getAllCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        PagedResponse<CompanyResponse> companies = adminService.getAllCompanies(page, size);
        return ResponseEntity.ok(ApiResponse.success("Companies fetched", companies));
    }

    @GetMapping("/jobs")
    @Operation(summary = "Monitor all job postings across the platform")
    public ResponseEntity<ApiResponse<PagedResponse<JobResponse>>> getAllJobs(
            @RequestParam(required = false) JobStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        PagedResponse<JobResponse> jobs = adminService.getAllJobs(status, page, size);
        return ResponseEntity.ok(ApiResponse.success("Platform jobs fetched", jobs));
    }

    @GetMapping("/applications")
    @Operation(summary = "Monitor all applications across the platform")
    public ResponseEntity<ApiResponse<PagedResponse<ApplicationResponse>>> getAllApplications(
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        PagedResponse<ApplicationResponse> apps = adminService.getAllApplications(status, page, size);
        return ResponseEntity.ok(ApiResponse.success("Platform applications fetched", apps));
    }
}
