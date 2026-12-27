package com.smarthire.service;

import com.smarthire.dto.request.ApplicationRequest;
import com.smarthire.dto.request.ApplicationStatusUpdateRequest;
import com.smarthire.dto.response.ApplicationResponse;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatusHistory;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Company;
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
import com.smarthire.mapper.ApplicationMapper;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.ApplicationStatusHistoryRepository;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.repository.ResumeRepository;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.impl.ApplicationServiceImpl;
import com.smarthire.validator.ApplicationStatusTransitionValidator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock private ApplicationRepository applicationRepository;
    @Mock private ApplicationStatusHistoryRepository historyRepository;
    @Mock private JobRepository jobRepository;
    @Mock private CandidateRepository candidateRepository;
    @Mock private RecruiterRepository recruiterRepository;
    @Mock private ResumeRepository resumeRepository;
    @Mock private NotificationService notificationService;

    private ApplicationServiceImpl applicationService;
    private User candidateUser;
    private Candidate candidate;
    private Company company;
    private Job openJob;
    private Resume resume;

    @BeforeEach
    void setUp() {
        applicationService = new ApplicationServiceImpl(
                applicationRepository,
                historyRepository,
                jobRepository,
                candidateRepository,
                recruiterRepository,
                resumeRepository,
                new ApplicationStatusTransitionValidator(),
                notificationService,
                new ApplicationMapper()
        );

        candidateUser = new User("Rohan", "rohan@test.com", "hash", Role.CANDIDATE);
        candidateUser.setId(10L);
        candidate = new Candidate(candidateUser, "9999999999");
        candidate.setId(20L);

        company = new Company();
        company.setId(30L);
        company.setName("TechNova");

        openJob = new Job();
        openJob.setId(40L);
        openJob.setTitle("Java Developer");
        openJob.setCompany(company);
        openJob.setStatus(JobStatus.OPEN);
        openJob.setApplicationDeadline(LocalDate.now().plusDays(10));

        resume = new Resume(candidate, "rohan.pdf", "uuid.pdf", "/tmp/uuid.pdf", "application/pdf", 1024L);
        resume.setId(50L);

        authenticateAs(candidateUser);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(User user) {
        CustomUserDetails details = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities()));
    }

    @Test
    void shouldApplyForJobAndRecordHistoryAndNotification() {
        ApplicationRequest request = new ApplicationRequest();
        request.setJobId(40L);
        request.setCoverLetter("Ready to contribute.");

        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(40L)).thenReturn(Optional.of(openJob));
        when(applicationRepository.existsByJobIdAndCandidateId(40L, 20L)).thenReturn(false);
        when(resumeRepository.findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(20L))
                .thenReturn(Optional.of(resume));
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> {
            Application saved = inv.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        ApplicationResponse response = applicationService.applyForJob(request);

        assertEquals(ApplicationStatus.APPLIED, response.getStatus());
        assertEquals(40L, response.getJobId());
        verify(historyRepository).save(any(ApplicationStatusHistory.class));
        verify(notificationService).sendNotification(
                eq(candidateUser), eq(NotificationType.APPLICATION_SUBMITTED), any(), any());
    }

    @Test
    void shouldRejectDuplicateApplication() {
        ApplicationRequest request = new ApplicationRequest();
        request.setJobId(40L);

        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(40L)).thenReturn(Optional.of(openJob));
        when(applicationRepository.existsByJobIdAndCandidateId(40L, 20L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> applicationService.applyForJob(request));
    }

    @Test
    void shouldRejectApplicationAfterDeadline() {
        openJob.setApplicationDeadline(LocalDate.now().minusDays(1));
        ApplicationRequest request = new ApplicationRequest();
        request.setJobId(40L);

        when(candidateRepository.findByUserId(10L)).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(40L)).thenReturn(Optional.of(openJob));

        assertThrows(BadRequestException.class, () -> applicationService.applyForJob(request));
    }

    @Test
    void shouldUpdateStatusAndNotifyCandidate() {
        User recruiterUser = new User("Ananya", "ananya@technova.in", "hash", Role.RECRUITER);
        recruiterUser.setId(11L);
        Recruiter recruiter = new Recruiter(recruiterUser, "Recruiter", "8888888888");
        recruiter.setId(21L);
        recruiter.setCompany(company);
        authenticateAs(recruiterUser);

        Application app = new Application(openJob, candidate, resume, "Cover");
        app.setId(100L);
        app.setStatus(ApplicationStatus.APPLIED);

        ApplicationStatusUpdateRequest updateRequest = new ApplicationStatusUpdateRequest();
        updateRequest.setStatus(ApplicationStatus.SHORTLISTED);
        updateRequest.setRemarks("Strong Spring Boot skills");

        when(recruiterRepository.findByUserId(11L)).thenReturn(Optional.of(recruiter));
        when(applicationRepository.findById(100L)).thenReturn(Optional.of(app));
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationResponse updated = applicationService.updateApplicationStatus(100L, updateRequest);

        assertEquals(ApplicationStatus.SHORTLISTED, updated.getStatus());
        verify(historyRepository).save(any(ApplicationStatusHistory.class));
        verify(notificationService).sendNotification(
                eq(candidateUser), eq(NotificationType.STATUS_UPDATED), any(), any());
    }
}
