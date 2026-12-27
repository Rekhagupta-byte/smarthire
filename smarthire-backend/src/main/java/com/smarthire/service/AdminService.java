package com.smarthire.service;

import com.smarthire.dto.response.AdminDashboardStatsResponse;
import com.smarthire.dto.response.ApplicationResponse;
import com.smarthire.dto.response.CompanyResponse;
import com.smarthire.dto.response.JobResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.dto.response.UserSummaryResponse;
import com.smarthire.enums.ApplicationStatus;
import com.smarthire.enums.JobStatus;
import com.smarthire.enums.Role;

/**
 * Service contract for Administrator platform oversight and moderation.
 */
public interface AdminService {

    AdminDashboardStatsResponse getDashboardStats();

    PagedResponse<UserSummaryResponse> getAllUsers(Role role, Boolean active, int page, int size);

    UserSummaryResponse updateUserStatus(Long userId, boolean active);

    PagedResponse<CompanyResponse> getAllCompanies(int page, int size);

    PagedResponse<JobResponse> getAllJobs(JobStatus status, int page, int size);

    PagedResponse<ApplicationResponse> getAllApplications(ApplicationStatus status, int page, int size);
}
