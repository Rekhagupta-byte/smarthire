package com.smarthire.service.impl;

import com.smarthire.dto.request.JobRequest;
import com.smarthire.dto.response.JobResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.entity.Job;
import com.smarthire.entity.Recruiter;
import com.smarthire.enums.EmploymentType;
import com.smarthire.enums.JobStatus;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.exception.UnauthorizedOperationException;
import com.smarthire.mapper.JobMapper;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.service.JobService;
import com.smarthire.util.JobSpecificationBuilder;
import com.smarthire.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * Implements job creation, dynamic search/filtering, pagination, ownership checks,
 * closure, deletion rules, and automatic deadline expiration handling.
 */
@Service
public class JobServiceImpl implements JobService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "postedAt", "title", "minSalary", "maxSalary", "applicationDeadline", "minExperience"
    );

    private final JobRepository jobRepository;
    private final RecruiterRepository recruiterRepository;
    private final ApplicationRepository applicationRepository;
    private final JobMapper jobMapper;

    public JobServiceImpl(
            JobRepository jobRepository,
            RecruiterRepository recruiterRepository,
            ApplicationRepository applicationRepository,
            JobMapper jobMapper) {
        this.jobRepository = jobRepository;
        this.recruiterRepository = recruiterRepository;
        this.applicationRepository = applicationRepository;
        this.jobMapper = jobMapper;
    }

    @Override
    @Transactional
    public PagedResponse<JobResponse> searchOpenJobs(
            String keyword,
            String location,
            EmploymentType employmentType,
            Integer experience,
            BigDecimal minSalary,
            String skill,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        jobRepository.markExpiredJobs(LocalDate.now());

        String safeSortField = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "postedAt";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, safeSortField));

        Specification<Job> spec = JobSpecificationBuilder.buildOpenJobSearch(
                keyword, location, employmentType, experience, minSalary, skill);

        Page<JobResponse> results = jobRepository.findAll(spec, pageable)
                .map(jobMapper::toResponse);
        return PagedResponse.from(results);
    }

    @Override
    @Transactional
    public JobResponse getJobById(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        if (job.getStatus() == JobStatus.OPEN && job.isDeadlinePassed()) {
            job.setStatus(JobStatus.EXPIRED);
            job = jobRepository.save(job);
        }
        return jobMapper.toResponse(job);
    }

    @Override
    @Transactional
    public PagedResponse<JobResponse> getMyPostedJobs(JobStatus status, int page, int size) {
        jobRepository.markExpiredJobs(LocalDate.now());
        Recruiter recruiter = getCurrentRecruiter();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "postedAt"));

        Page<Job> jobPage = (status != null)
                ? jobRepository.findByRecruiterIdAndStatus(recruiter.getId(), status, pageable)
                : jobRepository.findByRecruiterId(recruiter.getId(), pageable);

        return PagedResponse.from(jobPage.map(jobMapper::toResponse));
    }

    @Override
    @Transactional
    public JobResponse createJob(JobRequest request) {
        validateExperienceAndSalaryRanges(request);
        Recruiter recruiter = getCurrentRecruiter();
        if (recruiter.getCompany() == null) {
            throw new BadRequestException("Please create your company profile before posting a job");
        }

        Job job = new Job();
        job.setCompany(recruiter.getCompany());
        job.setRecruiter(recruiter);
        job.setStatus(JobStatus.OPEN);
        jobMapper.applyRequest(request, job);

        return jobMapper.toResponse(jobRepository.save(job));
    }

    @Override
    @Transactional
    public JobResponse updateJob(Long jobId, JobRequest request) {
        validateExperienceAndSalaryRanges(request);
        Recruiter recruiter = getCurrentRecruiter();
        Job job = findOwnedJob(jobId, recruiter);

        jobMapper.applyRequest(request, job);
        if (job.getStatus() == JobStatus.EXPIRED && !job.isDeadlinePassed()) {
            job.setStatus(JobStatus.OPEN);
        }
        return jobMapper.toResponse(jobRepository.save(job));
    }

    @Override
    @Transactional
    public JobResponse closeJob(Long jobId) {
        Recruiter recruiter = getCurrentRecruiter();
        Job job = findOwnedJob(jobId, recruiter);

        if (job.getStatus() == JobStatus.CLOSED) {
            throw new BadRequestException("Job is already closed");
        }
        job.setStatus(JobStatus.CLOSED);
        return jobMapper.toResponse(jobRepository.save(job));
    }

    @Override
    @Transactional
    public void deleteJob(Long jobId) {
        Recruiter recruiter = getCurrentRecruiter();
        Job job = findOwnedJob(jobId, recruiter);

        if (applicationRepository.existsByJobId(job.getId())) {
            throw new BadRequestException(
                    "Cannot delete a job that already has candidate applications. Close the job instead.");
        }
        jobRepository.delete(job);
    }

    private void validateExperienceAndSalaryRanges(JobRequest request) {
        if (request.getMaxExperience() < request.getMinExperience()) {
            throw new BadRequestException("Maximum experience must be greater than or equal to minimum experience");
        }
        if (request.getMinSalary() != null
                && request.getMaxSalary() != null
                && request.getMaxSalary().compareTo(request.getMinSalary()) < 0) {
            throw new BadRequestException("Maximum salary must be greater than or equal to minimum salary");
        }
    }

    private Job findOwnedJob(Long jobId, Recruiter recruiter) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job", "id", jobId));

        if (recruiter.getCompany() == null
                || !job.getCompany().getId().equals(recruiter.getCompany().getId())) {
            throw new UnauthorizedOperationException("You do not have permission to modify this job posting");
        }
        return job;
    }

    private Recruiter getCurrentRecruiter() {
        Long userId = SecurityUtils.getCurrentUserId();
        return recruiterRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
    }
}
