package com.smarthire.service.impl;

import com.smarthire.dto.request.JobRequest;
import com.smarthire.entity.Company;
import com.smarthire.entity.Job;
import com.smarthire.entity.Recruiter;
import com.smarthire.entity.User;
import com.smarthire.enums.EmploymentType;
import com.smarthire.enums.Role;
import com.smarthire.exception.BadRequestException;
import com.smarthire.mapper.JobMapper;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.security.CustomUserDetails;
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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceImplTest {

    @Mock
    private JobRepository jobRepository;
    @Mock
    private RecruiterRepository recruiterRepository;
    @Mock
    private ApplicationRepository applicationRepository;

    private JobServiceImpl jobService;
    private Recruiter recruiter;
    private Company company;

    @BeforeEach
    void setUp() {
        jobService = new JobServiceImpl(jobRepository, recruiterRepository, applicationRepository, new JobMapper());

        User recruiterUser = new User("Ananya Sharma", "ananya@technova.in", "hash", Role.RECRUITER);
        recruiterUser.setId(2L);
        company = new Company("TechNova", "SaaS", null, "Bengaluru", "201-500", "Desc");
        company.setId(1L);
        recruiter = new Recruiter(recruiterUser, "Senior Recruiter", "+91-9876500001");
        recruiter.setId(1L);
        recruiter.setCompany(company);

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
    void rejectsInvalidSalaryRange() {
        JobRequest request = new JobRequest();
        request.setTitle("Java Developer");
        request.setDescription("Build Spring Boot REST APIs and microservices.");
        request.setLocation("Bengaluru");
        request.setEmploymentType(EmploymentType.FULL_TIME);
        request.setMinExperience(1);
        request.setMaxExperience(3);
        request.setMinSalary(BigDecimal.valueOf(900_000));
        request.setMaxSalary(BigDecimal.valueOf(500_000));
        request.setVacancies(1);
        request.setApplicationDeadline(LocalDate.now().plusDays(15));
        request.setSkills(List.of("Java"));

        assertThatThrownBy(() -> jobService.createJob(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("salary");
    }

    @Test
    void rejectsDeletingJobWithApplications() {
        Job job = new Job();
        job.setId(10L);
        job.setCompany(company);
        job.setRecruiter(recruiter);

        when(recruiterRepository.findByUserId(2L)).thenReturn(Optional.of(recruiter));
        when(jobRepository.findById(10L)).thenReturn(Optional.of(job));
        when(applicationRepository.existsByJobId(10L)).thenReturn(true);

        assertThatThrownBy(() -> jobService.deleteJob(10L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Close the job instead");
    }
}
