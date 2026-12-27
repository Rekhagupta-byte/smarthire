package com.smarthire.service.impl;

import com.smarthire.dto.request.InterviewFeedbackRequest;
import com.smarthire.dto.request.InterviewRescheduleRequest;
import com.smarthire.dto.request.InterviewScheduleRequest;
import com.smarthire.dto.response.InterviewResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatusHistory;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Interview;
import com.smarthire.entity.Recruiter;
import com.smarthire.enums.ApplicationStatus;
import com.smarthire.enums.InterviewResult;
import com.smarthire.enums.InterviewStatus;
import com.smarthire.enums.NotificationType;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.exception.UnauthorizedOperationException;
import com.smarthire.mapper.InterviewMapper;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.ApplicationStatusHistoryRepository;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.InterviewRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.service.InterviewService;
import com.smarthire.service.NotificationService;
import com.smarthire.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements interview scheduling, rescheduling, cancellation, feedback,
 * and candidate/recruiter schedule views with email + in-app notifications.
 */
@Service
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final RecruiterRepository recruiterRepository;
    private final CandidateRepository candidateRepository;
    private final NotificationService notificationService;
    private final InterviewMapper interviewMapper;

    public InterviewServiceImpl(
            InterviewRepository interviewRepository,
            ApplicationRepository applicationRepository,
            ApplicationStatusHistoryRepository historyRepository,
            RecruiterRepository recruiterRepository,
            CandidateRepository candidateRepository,
            NotificationService notificationService,
            InterviewMapper interviewMapper) {
        this.interviewRepository = interviewRepository;
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.recruiterRepository = recruiterRepository;
        this.candidateRepository = candidateRepository;
        this.notificationService = notificationService;
        this.interviewMapper = interviewMapper;
    }

    @Override
    @Transactional
    public InterviewResponse scheduleInterview(InterviewScheduleRequest request) {
        Recruiter recruiter = getCurrentRecruiter();
        Application application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", request.getApplicationId()));

        verifyRecruiterOwnership(recruiter, application);

        ApplicationStatus currentStatus = application.getStatus();
        if (currentStatus != ApplicationStatus.SHORTLISTED
                && currentStatus != ApplicationStatus.INTERVIEW_SCHEDULED) {
            throw new BadRequestException(
                    "Candidate must be SHORTLISTED before scheduling an interview. Current status: " + currentStatus);
        }

        Interview interview = new Interview();
        interview.setApplication(application);
        interview.setScheduledBy(recruiter);
        interview.setScheduledAt(request.getScheduledAt());
        interview.setDurationMinutes(request.getDurationMinutes());
        interview.setInterviewType(request.getInterviewType());
        interview.setMeetingDetails(request.getMeetingDetails().trim());
        interview.setStatus(InterviewStatus.SCHEDULED);
        interview.setResult(InterviewResult.PENDING);

        Interview savedInterview = interviewRepository.save(interview);

        if (currentStatus != ApplicationStatus.INTERVIEW_SCHEDULED) {
            application.setStatus(ApplicationStatus.INTERVIEW_SCHEDULED);
            applicationRepository.save(application);
            historyRepository.save(new ApplicationStatusHistory(
                    application,
                    currentStatus,
                    ApplicationStatus.INTERVIEW_SCHEDULED,
                    recruiter.getUser(),
                    "Interview scheduled (" + request.getInterviewType() + ")"
            ));
        }

        notificationService.sendNotification(
                application.getCandidate().getUser(),
                NotificationType.INTERVIEW_SCHEDULED,
                "Interview Scheduled",
                String.format("Your %s interview for '%s' at %s is scheduled for %s. Details: %s",
                        savedInterview.getInterviewType(),
                        application.getJob().getTitle(),
                        application.getJob().getCompany().getName(),
                        savedInterview.getScheduledAt(),
                        savedInterview.getMeetingDetails())
        );

        return interviewMapper.toResponse(savedInterview);
    }

    @Override
    @Transactional
    public InterviewResponse rescheduleInterview(Long interviewId, InterviewRescheduleRequest request) {
        Recruiter recruiter = getCurrentRecruiter();
        Interview interview = findOwnedInterview(interviewId, recruiter);

        if (!interview.getStatus().isActive()) {
            throw new BadRequestException(
                    "Only scheduled or rescheduled interviews can be rescheduled");
        }

        interview.setScheduledAt(request.getScheduledAt());
        interview.setDurationMinutes(request.getDurationMinutes());
        interview.setInterviewType(request.getInterviewType());
        interview.setMeetingDetails(request.getMeetingDetails().trim());
        interview.setStatus(InterviewStatus.RESCHEDULED);

        Interview saved = interviewRepository.save(interview);
        Application application = saved.getApplication();

        notificationService.sendNotification(
                application.getCandidate().getUser(),
                NotificationType.INTERVIEW_RESCHEDULED,
                "Interview Rescheduled",
                String.format("Your interview for '%s' at %s has been rescheduled to %s. Details: %s",
                        application.getJob().getTitle(),
                        application.getJob().getCompany().getName(),
                        saved.getScheduledAt(),
                        saved.getMeetingDetails())
        );

        return interviewMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public InterviewResponse cancelInterview(Long interviewId, String reason) {
        Recruiter recruiter = getCurrentRecruiter();
        Interview interview = findOwnedInterview(interviewId, recruiter);

        if (!interview.getStatus().isActive()) {
            throw new BadRequestException("Interview is already " + interview.getStatus());
        }

        interview.setStatus(InterviewStatus.CANCELLED);
        if (reason != null && !reason.trim().isEmpty()) {
            interview.setFeedback("Cancelled: " + reason.trim());
        }
        Interview saved = interviewRepository.save(interview);
        Application application = saved.getApplication();

        notificationService.sendNotification(
                application.getCandidate().getUser(),
                NotificationType.INTERVIEW_CANCELLED,
                "Interview Cancelled",
                String.format("Your scheduled interview for '%s' at %s has been cancelled.",
                        application.getJob().getTitle(),
                        application.getJob().getCompany().getName())
        );

        return interviewMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public InterviewResponse submitFeedback(Long interviewId, InterviewFeedbackRequest request) {
        Recruiter recruiter = getCurrentRecruiter();
        Interview interview = findOwnedInterview(interviewId, recruiter);

        if (interview.getStatus() == InterviewStatus.CANCELLED) {
            throw new BadRequestException("Cannot submit feedback for a cancelled interview");
        }

        interview.setFeedback(request.getFeedback().trim());
        interview.setResult(request.getResult());
        interview.setStatus(InterviewStatus.COMPLETED);

        return interviewMapper.toResponse(interviewRepository.save(interview));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<InterviewResponse> getMyCandidateInterviews(int page, int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Candidate candidate = candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "scheduledAt"));
        Page<InterviewResponse> interviews = interviewRepository
                .findByApplicationCandidateId(candidate.getId(), pageable)
                .map(interviewMapper::toResponse);
        return PagedResponse.from(interviews);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<InterviewResponse> getMyRecruiterInterviews(InterviewStatus status, int page, int size) {
        Recruiter recruiter = getCurrentRecruiter();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "scheduledAt"));

        Page<Interview> interviews = (status != null)
                ? interviewRepository.findByScheduledByIdAndStatus(recruiter.getId(), status, pageable)
                : interviewRepository.findByScheduledById(recruiter.getId(), pageable);

        return PagedResponse.from(interviews.map(interviewMapper::toResponse));
    }

    private Interview findOwnedInterview(Long interviewId, Recruiter recruiter) {
        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview", "id", interviewId));
        verifyRecruiterOwnership(recruiter, interview.getApplication());
        return interview;
    }

    private void verifyRecruiterOwnership(Recruiter recruiter, Application application) {
        if (recruiter.getCompany() == null
                || !application.getJob().getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new UnauthorizedOperationException("You do not have permission to manage interviews for this job");
        }
    }

    private Recruiter getCurrentRecruiter() {
        Long userId = SecurityUtils.getCurrentUserId();
        return recruiterRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
    }
}
