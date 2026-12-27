package com.smarthire.service.impl;

import com.smarthire.dto.request.InterviewScheduleRequest;
import com.smarthire.dto.response.InterviewResponse;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatusHistory;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Company;
import com.smarthire.entity.Interview;
import com.smarthire.entity.Job;
import com.smarthire.entity.Recruiter;
import com.smarthire.entity.User;
import com.smarthire.enums.ApplicationStatus;
import com.smarthire.enums.InterviewStatus;
import com.smarthire.enums.InterviewType;
import com.smarthire.enums.NotificationType;
import com.smarthire.enums.Role;
import com.smarthire.exception.BadRequestException;
import com.smarthire.mapper.InterviewMapper;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.ApplicationStatusHistoryRepository;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.InterviewRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.NotificationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterviewServiceImplTest {

    @Mock
    private InterviewRepository interviewRepository;
    @Mock
    private ApplicationRepository applicationRepository;
    @Mock
    private ApplicationStatusHistoryRepository historyRepository;
    @Mock
    private RecruiterRepository recruiterRepository;
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private NotificationService notificationService;

    private InterviewServiceImpl interviewService;
    private Recruiter recruiter;
    private User candidateUser;
    private Application application;

    @BeforeEach
    void setUp() {
        interviewService = new InterviewServiceImpl(
                interviewRepository,
                applicationRepository,
                historyRepository,
                recruiterRepository,
                candidateRepository,
                notificationService,
                new InterviewMapper()
        );

        User recruiterUser = new User("Ananya Sharma", "ananya@technova.in", "hash", Role.RECRUITER);
        recruiterUser.setId(2L);
        Company company = new Company("TechNova", "SaaS", null, "Bengaluru", "201-500", "Desc");
        company.setId(1L);
        recruiter = new Recruiter(recruiterUser, "Senior Recruiter", "+91-9876500001");
        recruiter.setId(1L);
        recruiter.setCompany(company);

        candidateUser = new User("Rohan Verma", "rohan@example.com", "hash", Role.CANDIDATE);
        candidateUser.setId(4L);
        Candidate candidate = new Candidate(candidateUser, "+91-9811111111");
        candidate.setId(1L);

        Job job = new Job();
        job.setId(10L);
        job.setCompany(company);
        job.setRecruiter(recruiter);
        job.setTitle("Java Full Stack Developer");

        application = new Application();
        application.setId(50L);
        application.setJob(job);
        application.setCandidate(candidate);
        application.setStatus(ApplicationStatus.SHORTLISTED);

        CustomUserDetails details = new CustomUserDetails(recruiterUser);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void schedulesInterviewUpdatesStatusAndNotifiesCandidate() {
        InterviewScheduleRequest request = new InterviewScheduleRequest();
        request.setApplicationId(50L);
        request.setScheduledAt(Instant.now().plus(2, ChronoUnit.DAYS));
        request.setDurationMinutes(45);
        request.setInterviewType(InterviewType.ONLINE);
        request.setMeetingDetails("https://meet.google.com/abc-defg-hij");

        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.of(recruiter));
        when(applicationRepository.findById(50L)).thenReturn(Optional.of(application));
        when(interviewRepository.save(any(Interview.class))).thenAnswer(inv -> {
            Interview interview = inv.getArgument(0);
            interview.setId(77L);
            return interview;
        });

        InterviewResponse response = interviewService.scheduleInterview(request);

        assertThat(response.getId()).isEqualTo(77L);
        assertThat(response.getStatus()).isEqualTo(InterviewStatus.SCHEDULED);
        assertThat(application.getStatus()).isEqualTo(ApplicationStatus.INTERVIEW_SCHEDULED);
        verify(historyRepository).save(any(ApplicationStatusHistory.class));
        verify(notificationService).sendNotification(
                eq(candidateUser), eq(NotificationType.INTERVIEW_SCHEDULED), any(), any());
    }

    @Test
    void rejectsSchedulingForNonShortlistedApplication() {
        application.setStatus(ApplicationStatus.APPLIED);

        InterviewScheduleRequest request = new InterviewScheduleRequest();
        request.setApplicationId(50L);
        request.setScheduledAt(Instant.now().plus(2, ChronoUnit.DAYS));
        request.setDurationMinutes(45);
        request.setInterviewType(InterviewType.ONLINE);
        request.setMeetingDetails("https://meet.google.com/abc-defg-hij");

        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.of(recruiter));
        when(applicationRepository.findById(50L)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> interviewService.scheduleInterview(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("SHORTLISTED");
    }
}
