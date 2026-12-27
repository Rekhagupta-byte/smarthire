package com.smarthire.service;

import com.smarthire.dto.request.JobRequest;
import com.smarthire.dto.response.JobResponse;
import com.smarthire.entity.Company;
import com.smarthire.entity.Job;
import com.smarthire.entity.Recruiter;
import com.smarthire.entity.User;
import com.smarthire.enums.EmploymentType;
import com.smarthire.enums.JobStatus;
import com.smarthire.enums.Role;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.UnauthorizedOperationException;
import com.smarthire.mapper.JobMapper;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.service.impl.JobServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock private JobRepository jobRepository;
    @Mock private RecruiterRepository recruiterRepository;
    @Mock private ApplicationRepository applicationRepository;

    private JobServiceImpl jobService;
    private Recruiter recruiter;
    private Company company;

    @BeforeEach
    void setUp() {
        jobService = new JobServiceImpl(
                jobRepository, recruiterRepository, applicationRepository, new JobMapper());

        User user = new User("Ananya", "ananya@technova.in", "hash", Role.RECRUITER);
        user.setId(1L);

        company = new Company();
        company.setId(10L);
        company.setName("TechNova");
        company.setLocation("Bengaluru");

        recruiter = new Recruiter(user, "Senior Recruiter", "9999999999");
        recruiter.setId(2L);
        recruiter.setCompany(company);

        CustomUserDetails details = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private JobRequest buildValidRequest() {
        JobRequest request = new JobRequest();
        request.setTitle("Java Backend Engineer");
        request.setDescription("Build scalable Spring Boot APIs and MySQL services.");
        request.setLocation("Bengaluru");
        request.setEmploymentType(EmploymentType.FULL_TIME);
        request.setMinExperience(1);
        request.setMaxExperience(3);
        request.setMinSalary(BigDecimal.valueOf(600000));
        request.setMaxSalary(BigDecimal.valueOf(900000));
        request.setVacancies(2);
        request.setApplicationDeadline(LocalDate.now().plusDays(30));
        request.setSkills(List.of("Java", "Spring Boot", "MySQL"));
        return request;
    }

    @Test
    void shouldCreateJobWhenRecruiterHasCompany() {
        when(recruiterRepository.findByUserId(1L)).thenReturn(Optional.of(recruiter));
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> {
            Job saved = inv.getArgument(0);
            saved.setId(101L);
            return saved;
        });

        JobResponse response = jobService.createJob(buildValidRequest());

        assertEquals(101L, response.getId());
        assertEquals("TechNova", response.getCompanyName());
        assertEquals(JobStatus.OPEN, response.getStatus());
        assertEquals(3, response.getSkills().size());
    }

    @Test
    void shouldRejectJobCreationWithoutCompanyProfile() {
        recruiter.setCompany(null);
        when(recruiterRepository.findByUserId(1L)).thenReturn(Optional.of(recruiter));

        assertThrows(BadRequestException.class, () -> jobService.createJob(buildValidRequest()));
    }

    @Test
    void shouldRejectUpdateByRecruiterFromDifferentCompany() {
        Company otherCompany = new Company();
        otherCompany.setId(99L);

        Job otherJob = new Job();
        otherJob.setId(55L);
        otherJob.setCompany(otherCompany);

        when(recruiterRepository.findByUserId(1L)).thenReturn(Optional.of(recruiter));
        when(jobRepository.findById(55L)).thenReturn(Optional.of(otherJob));

        assertThrows(UnauthorizedOperationException.class,
                () -> jobService.updateJob(55L, buildValidRequest()));
    }

    @Test
    void shouldPreventDeletingJobWithExistingApplications() {
        Job ownedJob = new Job();
        ownedJob.setId(55L);
        ownedJob.setCompany(company);

        when(recruiterRepository.findByUserId(1L)).thenReturn(Optional.of(recruiter));
        when(jobRepository.findById(55L)).thenReturn(Optional.of(ownedJob));
        when(applicationRepository.existsByJobId(55L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> jobService.deleteJob(55L));
    }
}
