package com.smarthire.mapper;

import com.smarthire.dto.response.InterviewResponse;
import com.smarthire.entity.Interview;
import org.springframework.stereotype.Component;

/**
 * Maps Interview entities into InterviewResponse DTOs.
 */
@Component
public class InterviewMapper {

    public InterviewResponse toResponse(Interview interview) {
        InterviewResponse response = new InterviewResponse();
        response.setId(interview.getId());
        response.setApplicationId(interview.getApplication().getId());
        response.setJobId(interview.getApplication().getJob().getId());
        response.setJobTitle(interview.getApplication().getJob().getTitle());
        response.setCompanyName(interview.getApplication().getJob().getCompany().getName());
        response.setCandidateId(interview.getApplication().getCandidate().getId());
        response.setCandidateName(interview.getApplication().getCandidate().getUser().getFullName());
        response.setCandidateEmail(interview.getApplication().getCandidate().getUser().getEmail());
        response.setRecruiterName(interview.getScheduledBy().getUser().getFullName());
        response.setScheduledAt(interview.getScheduledAt());
        response.setDurationMinutes(interview.getDurationMinutes());
        response.setInterviewType(interview.getInterviewType());
        response.setMeetingDetails(interview.getMeetingDetails());
        response.setStatus(interview.getStatus());
        response.setFeedback(interview.getFeedback());
        response.setResult(interview.getResult());
        response.setCreatedAt(interview.getCreatedAt());
        return response;
    }
}
