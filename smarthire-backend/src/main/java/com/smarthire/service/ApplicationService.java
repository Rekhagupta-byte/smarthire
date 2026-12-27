package com.smarthire.service;

import com.smarthire.dto.request.ApplicationRequest;
import com.smarthire.dto.request.ApplicationStatusUpdateRequest;
import com.smarthire.dto.response.ApplicationHistoryResponse;
import com.smarthire.dto.response.ApplicationResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.enums.ApplicationStatus;

import java.util.List;

/**
 * Service contract for job applications, stage transitions, withdrawals, and audit history.
 */
public interface ApplicationService {

    ApplicationResponse applyForJob(ApplicationRequest request);

    PagedResponse<ApplicationResponse> getMyApplications(int page, int size);

    ApplicationResponse withdrawApplication(Long applicationId);

    PagedResponse<ApplicationResponse> getApplicationsForJob(Long jobId, ApplicationStatus status, int page, int size);

    ApplicationResponse updateApplicationStatus(Long applicationId, ApplicationStatusUpdateRequest request);

    List<ApplicationHistoryResponse> getApplicationHistory(Long applicationId);
}
