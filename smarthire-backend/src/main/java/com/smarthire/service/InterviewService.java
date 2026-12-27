package com.smarthire.service;

import com.smarthire.dto.request.InterviewFeedbackRequest;
import com.smarthire.dto.request.InterviewRescheduleRequest;
import com.smarthire.dto.request.InterviewScheduleRequest;
import com.smarthire.dto.response.InterviewResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.enums.InterviewStatus;

/**
 * Service contract for scheduling, rescheduling, cancelling, and evaluating interviews.
 */
public interface InterviewService {

    InterviewResponse scheduleInterview(InterviewScheduleRequest request);

    InterviewResponse rescheduleInterview(Long interviewId, InterviewRescheduleRequest request);

    InterviewResponse cancelInterview(Long interviewId, String reason);

    InterviewResponse submitFeedback(Long interviewId, InterviewFeedbackRequest request);

    PagedResponse<InterviewResponse> getMyCandidateInterviews(int page, int size);

    PagedResponse<InterviewResponse> getMyRecruiterInterviews(InterviewStatus status, int page, int size);
}
