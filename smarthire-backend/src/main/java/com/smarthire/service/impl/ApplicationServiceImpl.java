package com.smarthire.service.impl;

import com.smarthire.dto.request.ApplicationRequest;
import com.smarthire.dto.request.ApplicationStatusUpdateRequest;
import com.smarthire.dto.response.ApplicationHistoryResponse;
import com.smarthire.dto.response.ApplicationResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatusHistory;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Job;
import com.smarthire.entity.Recruiter;
import com.smarthire.entity.Resume;
import com.smarthire.entity.User;
import com.smarthire.enums.ApplicationStatus;
import com.smarthire.enums.JobStatus;
import com.smarthire.enums.NotificationType;
import com.smarthire.enums.Role;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.exception.UnauthorizedOperationException;
import com.smarthire.mapper.ApplicationMapper;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.ApplicationStatusHistoryRepository;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.repository.ResumeRepository;
import com.smarthire.service.ApplicationService;
import com.smarthire.service.NotificationService;
import com.smarthire.util.SecurityUtils;
import com.smarthire.validator.ApplicationStatusTransitionValidator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implements end-to-end application lifecycle, duplicate prevention,
 * transactional audit history recording, and notification triggers.
 */
@Service
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationStatusHistoryRepository historyRepository;
    private final JobRepository jobRepository;
    private final CandidateRepository candidateRepository;
    private final RecruiterRepository recruiterRepository;
    private final ResumeRepository resumeRepository;
    private final ApplicationStatusTransitionValidator transitionValidator;
    private final NotificationService notificationService;
    private final ApplicationMapper applicationMapper;

    public ApplicationServiceImpl(
            ApplicationRepository applicationRepository,
            ApplicationStatusHistoryRepository historyRepository,
            JobRepository jobRepository,
            CandidateRepository candidateRepository,
            RecruiterRepository recruiterRepository,
            ResumeRepository resumeRepository,
            ApplicationStatusTransitionValidator transitionValidator,
            NotificationService notificationService,
            ApplicationMapper applicationMapper) {
        this.applicationRepository = applicationRepository;
        this.historyRepository = historyRepository;
        this.jobRepository = jobRepository;
        this.candidateRepository = candidateRepository;
        this.recruiterRepository = recruiterRepository;
        this.resumeRepository = resumeRepository;
        this.transitionValidator = transitionValidator;
        this.notificationService = notificationService;
        this.applicationMapper = applicationMapper;
    }

    @Override
    @Transactional
    public ApplicationResponse applyForJob(ApplicationRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Candidate candidate = candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));

        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", request.getJobId()));

        if (job.getStatus() == JobStatus.OPEN && job.isDeadlinePassed()) {
            job.setStatus(JobStatus.EXPIRED);
            jobRepository.save(job);
        }

        if (!job.getStatus().isAcceptingApplications() || job.isDeadlinePassed()) {
            throw new BadRequestException("This job is no longer accepting applications");
        }

        if (applicationRepository.existsByJobIdAndCandidateId(job.getId(), candidate.getId())) {
            throw new DuplicateResourceException("You have already applied for this job");
        }

        Resume activeResume = resumeRepository
                .findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(candidate.getId())
                .orElseThrow(() -> new BadRequestException("Please upload your PDF resume before applying"));

        String coverLetter = request.getCoverLetter() != null ? request.getCoverLetter().trim() : null;
        Application application = new Application(job, candidate, activeResume, coverLetter);
        Application savedApplication = applicationRepository.save(application);

        ApplicationStatusHistory initialHistory = new ApplicationStatusHistory(
                savedApplication,
                null,
                ApplicationStatus.APPLIED,
                candidate.getUser(),
                "Candidate submitted application"
        );
        historyRepository.save(initialHistory);

        notificationService.sendNotification(
                candidate.getUser(),
                NotificationType.APPLICATION_SUBMITTED,
                "Application Submitted",
                String.format("Your application for '%s' at %s has been received.",
                        job.getTitle(), job.getCompany().getName())
        );

        return applicationMapper.toResponse(savedApplication);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ApplicationResponse> getMyApplications(int page, int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Candidate candidate = candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appliedAt"));
        Page<ApplicationResponse> apps = applicationRepository
                .findByCandidateId(candidate.getId(), pageable)
                .map(applicationMapper::toResponse);
        return PagedResponse.from(apps);
    }

    @Override
    @Transactional
    public ApplicationResponse withdrawApplication(Long applicationId) {
        Long userId = SecurityUtils.getCurrentUserId();
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));

        if (!application.getCandidate().getUser().getId().equals(userId)) {
            throw new UnauthorizedOperationException("You can only withdraw your own applications");
        }

        ApplicationStatus previous = application.getStatus();
        transitionValidator.validateCandidateWithdrawal(previous);

        application.setStatus(ApplicationStatus.WITHDRAWN);
        Application saved = applicationRepository.save(application);

        historyRepository.save(new ApplicationStatusHistory(
                saved,
                previous,
                ApplicationStatus.WITHDRAWN,
                application.getCandidate().getUser(),
                "Application withdrawn by candidate"
        ));

        notificationService.sendNotification(
                application.getCandidate().getUser(),
                NotificationType.STATUS_UPDATED,
                "Application Withdrawn",
                String.format("You withdrew your application for '%s'.", application.getJob().getTitle())
        );

        return applicationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ApplicationResponse> getApplicationsForJob(
            Long jobId, ApplicationStatus status, int page, int size) {
        Recruiter recruiter = getCurrentRecruiter();
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        verifyRecruiterOwnsJob(recruiter, job);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appliedAt"));
        Page<Application> applications = (status != null)
                ? applicationRepository.findByJobIdAndStatus(jobId, status, pageable)
                : applicationRepository.findByJobId(jobId, pageable);

        return PagedResponse.from(applications.map(applicationMapper::toResponse));
    }

    @Override
    @Transactional
    public ApplicationResponse updateApplicationStatus(
            Long applicationId, ApplicationStatusUpdateRequest request) {
        Recruiter recruiter = getCurrentRecruiter();
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));

        verifyRecruiterOwnsJob(recruiter, application.getJob());

        ApplicationStatus previous = application.getStatus();
        ApplicationStatus target = request.getStatus();
        transitionValidator.validateRecruiterTransition(previous, target);

        application.setStatus(target);
        Application saved = applicationRepository.save(application);

        User changedBy = recruiter.getUser();
        historyRepository.save(new ApplicationStatusHistory(
                saved,
                previous,
                target,
                changedBy,
                request.getRemarks() != null ? request.getRemarks().trim() : null
        ));

        notificationService.sendNotification(
                application.getCandidate().getUser(),
                NotificationType.STATUS_UPDATED,
                "Application Status Updated",
                String.format("Your application for '%s' at %s is now %s.",
                        application.getJob().getTitle(),
                        application.getJob().getCompany().getName(),
                        target.name())
        );

        return applicationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationHistoryResponse> getApplicationHistory(Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", "id", applicationId));

        verifyHistoryReadAccess(application);

        return historyRepository.findByApplicationIdOrderByChangedAtAsc(applicationId)
                .stream()
                .map(applicationMapper::toHistoryResponse)
                .toList();
    }

    private void verifyHistoryReadAccess(Application application) {
        Role role = SecurityUtils.getCurrentUserRole();
        Long userId = SecurityUtils.getCurrentUserId();

        if (role == Role.ADMIN) {
            return;
        }
        if (role == Role.CANDIDATE && application.getCandidate().getUser().getId().equals(userId)) {
            return;
        }
        if (role == Role.RECRUITER) {
            Recruiter recruiter = getCurrentRecruiter();
            verifyRecruiterOwnsJob(recruiter, application.getJob());
            return;
        }
        throw new UnauthorizedOperationException("You do not have permission to view this application history");
    }

    private void verifyRecruiterOwnsJob(Recruiter recruiter, Job job) {
        if (recruiter.getCompany() == null
                || !job.getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new UnauthorizedOperationException("You do not have permission to manage applications for this job");
        }
    }

    private Recruiter getCurrentRecruiter() {
        Long userId = SecurityUtils.getCurrentUserId();
        return recruiterRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
    }
}
