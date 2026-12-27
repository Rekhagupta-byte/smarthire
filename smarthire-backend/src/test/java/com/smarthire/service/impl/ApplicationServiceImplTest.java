package com.smarthire.service.impl;

import com.smarthire.dto.request.ApplicationRequest;
import com.smarthire.dto.response.ApplicationResponse;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatusHistory;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Company;
import com.smarthire.entity.Job;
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
import com.smarthire.service.NotificationService;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

    @Mock
    private ApplicationRepository applicationRepository;
    @Mock
    private ApplicationStatusHistoryRepository historyRepository;
    @Mock
    private JobRepository jobRepository;
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private RecruiterRepository recruiterRepository;
    @Mock
    private ResumeRepository resumeRepository;
    @Mock
    private NotificationService notificationService;

    private ApplicationServiceImpl applicationService;
    private User candidateUser;
    private Candidate candidate;
    private Job openJob;
    private Resume activeResume;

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

        candidateUser = new User("Rohan Verma", "rohan@example.com", "hash", Role.CANDIDATE);
        candidateUser.setId(4L);
        candidate = new Candidate(candidateUser, "+91-9811111111");
        candidate.setId(1L);

        Company company = new Company("TechNova", "SaaS", null, "Bengaluru", "201-500", "Desc");
        company.setId(1L);
        openJob = new Job();
        openJob.setId(10L);
        openJob.setCompany(company);
        openJob.setTitle("Java Full Stack Developer");
        openJob.setStatus(JobStatus.OPEN);
        openJob.setApplicationDeadline(LocalDate.now().plusDays(30));

        activeResume = new Resume(candidate, "resume.pdf", "c1-abc.pdf", "/tmp/c1-abc.pdf", "application/pdf", 1024L);
        activeResume.setId(7L);

        CustomUserDetails details = new CustomUserDetails(candidateUser);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void submitsApplicationRecordsHistoryAndSendsNotification() {
        ApplicationRequest request = new ApplicationRequest();
        request.setJobId(10L);
        request.setCoverLetter("Excited to apply");

        when(candidateRepository.findByUserId(4L)).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(openJob));
        when(applicationRepository.existsByJobIdAndCandidateId(10L, 1L)).thenReturn(false);
        when(resumeRepository.findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(1L))
                .thenReturn(Optional.of(activeResume));
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> {
            Application app = inv.getArgument(0);
            app.setId(99L);
            return app;
        });

        ApplicationResponse response = applicationService.applyForJob(request);

        assertThat(response.getId()).isEqualTo(99L);
        assertThat(response.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
        verify(historyRepository).save(any(ApplicationStatusHistory.class));
        verify(notificationService).sendNotification(
                eq(candidateUser), eq(NotificationType.APPLICATION_SUBMITTED), any(), any());
    }

    @Test
    void rejectsDuplicateApplication() {
        ApplicationRequest request = new ApplicationRequest();
        request.setJobId(10L);

        when(candidateRepository.findByUserId(4L)).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(openJob));
        when(applicationRepository.existsByJobIdAndCandidateId(10L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> applicationService.applyForJob(request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void rejectsApplicationWhenResumeMissing() {
        ApplicationRequest request = new ApplicationRequest();
        request.setJobId(10L);

        when(candidateRepository.findByUserId(4L)).thenReturn(Optional.of(candidate));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(openJob));
        when(applicationRepository.existsByJobIdAndCandidateId(10L, 1L)).thenReturn(false);
        when(resumeRepository.findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> applicationService.applyForJob(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("resume");
    }
}
