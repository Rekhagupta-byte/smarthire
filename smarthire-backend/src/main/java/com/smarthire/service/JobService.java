package com.smarthire.service;

import com.smarthire.dto.request.JobRequest;
import com.smarthire.dto.response.JobResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.enums.EmploymentType;
import com.smarthire.enums.JobStatus;

import java.math.BigDecimal;

/**
 * Service contract for job creation, search, filtering, closure, and expiration.
 */
public interface JobService {

    PagedResponse<JobResponse> searchOpenJobs(
            String keyword,
            String location,
            EmploymentType employmentType,
            Integer experience,
            BigDecimal minSalary,
            String skill,
            int page,
            int size,
            String sortBy,
            String sortDir);

    JobResponse getJobById(Long jobId);

    PagedResponse<JobResponse> getMyPostedJobs(JobStatus status, int page, int size);

    JobResponse createJob(JobRequest request);

    JobResponse updateJob(Long jobId, JobRequest request);

    JobResponse closeJob(Long jobId);

    void deleteJob(Long jobId);
}
