package com.smarthire.mapper;

import com.smarthire.dto.response.ApplicationHistoryResponse;
import com.smarthire.dto.response.ApplicationResponse;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatusHistory;
import org.springframework.stereotype.Component;

/**
 * Maps Application and ApplicationStatusHistory entities to DTOs.
 */
@Component
public class ApplicationMapper {

    public ApplicationResponse toResponse(Application application) {
        ApplicationResponse response = new ApplicationResponse();
        response.setId(application.getId());
        response.setJobId(application.getJob().getId());
        response.setJobTitle(application.getJob().getTitle());
        response.setCompanyName(application.getJob().getCompany().getName());
        response.setJobLocation(application.getJob().getLocation());
        response.setCandidateId(application.getCandidate().getId());
        response.setCandidateName(application.getCandidate().getUser().getFullName());
        response.setCandidateEmail(application.getCandidate().getUser().getEmail());
        response.setCandidateExperienceYears(application.getCandidate().getTotalExperienceYears());
        response.setResumeId(application.getResume().getId());
        response.setResumeFileName(application.getResume().getOriginalFileName());
        response.setStatus(application.getStatus());
        response.setCoverLetter(application.getCoverLetter());
        response.setAppliedAt(application.getAppliedAt());
        response.setUpdatedAt(application.getUpdatedAt());
        return response;
    }

    public ApplicationHistoryResponse toHistoryResponse(ApplicationStatusHistory history) {
        ApplicationHistoryResponse response = new ApplicationHistoryResponse();
        response.setId(history.getId());
        response.setPreviousStatus(history.getPreviousStatus());
        response.setNewStatus(history.getNewStatus());
        response.setChangedByName(history.getChangedBy().getFullName());
        response.setChangedByRole(history.getChangedBy().getRole());
        response.setRemarks(history.getRemarks());
        response.setChangedAt(history.getChangedAt());
        return response;
    }
}
