package com.smarthire.service;

import com.smarthire.dto.request.InterviewRescheduleRequest;
import com.smarthire.dto.request.InterviewScheduleRequest;
import com.smarthire.dto.response.InterviewResponse;
import com.smarthire.entity.Application;
import com.smarthire.entity.ApplicationStatusHistory;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Company;
import com.smarthire.entity.Interview;
import com.smarthire.entity.Job;
import com.smarthire.entity.Recruiter;
import com.smarthire.entity.Resume;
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
import com.smarthire.service.impl.InterviewServiceImpl;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterviewServiceTest {

    @Mock private InterviewRepository interviewRepository;
    @Mock private ApplicationRepository applicationRepository;
    @Mock private ApplicationStatusHistoryRepository historyRepository;
    @Mock private RecruiterRepository recruiterRepository;
    @Mock private CandidateRepository candidateRepository;
    @Mock private NotificationService notificationService;

    private InterviewServiceImpl interviewService;
    private User candidateUser;
    private Recruiter recruiter;
    private Application shortlistedApp;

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

        User recruiterUser = new User("Ananya", "ananya@technova.in", "hash", Role.RECRUITER);
        recruiterUser.setId(1L);
        Company company = new Company();
        company.setId(10L);
        company.setName("TechNova");

        recruiter = new Recruiter(recruiterUser, "Recruiter", "9999999999");
        recruiter.setId(2L);
        recruiter.setCompany(company);

        candidateUser = new User("Rohan", "rohan@test.com", "hash", Role.CANDIDATE);
        candidateUser.setId(3L);
        Candidate candidate = new Candidate(candidateUser, "8888888888");
        candidate.setId(4L);

        Job job = new Job();
        job.setId(5L);
        job.setTitle("Java Developer");
        job.setCompany(company);

        Resume resume = new Resume(candidate, "cv.pdf", "uuid.pdf", "/tmp/uuid.pdf", "application/pdf", 1024L);

        shortlistedApp = new Application(job, candidate, resume, "Cover");
        shortlistedApp.setId(20L);
        shortlistedApp.setStatus(ApplicationStatus.SHORTLISTED);

        CustomUserDetails details = new CustomUserDetails(recruiterUser);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldScheduleInterviewAndAdvanceApplicationStatus() {
        InterviewScheduleRequest request = new InterviewScheduleRequest();
        request.setApplicationId(20L);
        request.setScheduledAt(Instant.now().plus(2, ChronoUnit.DAYS));
        request.setDurationMinutes(45);
        request.setInterviewType(InterviewType.ONLINE);
        request.setMeetingDetails("https://meet.google.com/abc-xyz");

        when(recruiterRepository.findByUserId(1L)).thenReturn(Optional.of(recruiter));
        when(applicationRepository.findById(20L)).thenReturn(Optional.of(shortlistedApp));
        when(interviewRepository.save(any(Interview.class))).thenAnswer(inv -> {
            Interview saved = inv.getArgument(0);
            saved.setId(200L);
            return saved;
        });

        InterviewResponse response = interviewService.scheduleInterview(request);

        assertEquals(InterviewStatus.SCHEDULED, response.getStatus());
        assertEquals(ApplicationStatus.INTERVIEW_SCHEDULED, shortlistedApp.getStatus());
        verify(historyRepository).save(any(ApplicationStatusHistory.class));
        verify(notificationService).sendNotification(
                eq(candidateUser), eq(NotificationType.INTERVIEW_SCHEDULED), any(), any());
    }

    @Test
    void shouldRejectSchedulingWhenCandidateIsNotShortlisted() {
        shortlistedApp.setStatus(ApplicationStatus.APPLIED);
        InterviewScheduleRequest request = new InterviewScheduleRequest();
        request.setApplicationId(20L);
        request.setScheduledAt(Instant.now().plus(2, ChronoUnit.DAYS));
        request.setInterviewType(InterviewType.ONLINE);
        request.setMeetingDetails("https://meet.google.com/abc-xyz");

        when(recruiterRepository.findByUserId(1L)).thenReturn(Optional.of(recruiter));
        when(applicationRepository.findById(20L)).thenReturn(Optional.of(shortlistedApp));

        assertThrows(BadRequestException.class, () -> interviewService.scheduleInterview(request));
    }

    @Test
    void shouldRescheduleAndCancelInterviewWithNotifications() {
        Interview interview = new Interview();
        interview.setId(200L);
        interview.setApplication(shortlistedApp);
        interview.setScheduledBy(recruiter);
        interview.setStatus(InterviewStatus.SCHEDULED);
        interview.setInterviewType(InterviewType.ONLINE);
        interview.setMeetingDetails("https://meet.google.com/old");

        when(recruiterRepository.findByUserId(1L)).thenReturn(Optional.of(recruiter));
        when(interviewRepository.findById(200L)).thenReturn(Optional.of(interview));
        when(interviewRepository.save(any(Interview.class))).thenAnswer(inv -> inv.getArgument(0));

        InterviewRescheduleRequest reschedule = new InterviewRescheduleRequest();
        reschedule.setScheduledAt(Instant.now().plus(4, ChronoUnit.DAYS));
        reschedule.setDurationMinutes(60);
        reschedule.setInterviewType(InterviewType.ONLINE);
        reschedule.setMeetingDetails("https://meet.google.com/new");

        InterviewResponse rescheduled = interviewService.rescheduleInterview(200L, reschedule);
        assertEquals(InterviewStatus.RESCHEDULED, rescheduled.getStatus());
        verify(notificationService).sendNotification(
                eq(candidateUser), eq(NotificationType.INTERVIEW_RESCHEDULED), any(), any());

        InterviewResponse cancelled = interviewService.cancelInterview(200L, "Panel unavailable");
        assertEquals(InterviewStatus.CANCELLED, cancelled.getStatus());
        verify(notificationService).sendNotification(
                eq(candidateUser), eq(NotificationType.INTERVIEW_CANCELLED), any(), any());
    }
}
