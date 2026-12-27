package com.smarthire.service.impl;

import com.smarthire.dto.request.CompanyRequest;
import com.smarthire.dto.response.CandidateProfileResponse;
import com.smarthire.dto.response.CompanyResponse;
import com.smarthire.dto.response.RecruiterStatsResponse;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Company;
import com.smarthire.entity.Recruiter;
import com.smarthire.entity.Resume;
import com.smarthire.enums.ApplicationStatus;
import com.smarthire.enums.InterviewStatus;
import com.smarthire.enums.JobStatus;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.exception.UnauthorizedOperationException;
import com.smarthire.mapper.CandidateMapper;
import com.smarthire.mapper.CompanyMapper;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.CompanyRepository;
import com.smarthire.repository.InterviewRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.repository.ResumeRepository;
import com.smarthire.service.RecruiterService;
import com.smarthire.util.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements recruiter company management, dashboard statistics, and authorized applicant profile views.
 */
@Service
public class RecruiterServiceImpl implements RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final CandidateRepository candidateRepository;
    private final ResumeRepository resumeRepository;
    private final CompanyMapper companyMapper;
    private final CandidateMapper candidateMapper;

    public RecruiterServiceImpl(
            RecruiterRepository recruiterRepository,
            CompanyRepository companyRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository,
            InterviewRepository interviewRepository,
            CandidateRepository candidateRepository,
            ResumeRepository resumeRepository,
            CompanyMapper companyMapper,
            CandidateMapper candidateMapper) {
        this.recruiterRepository = recruiterRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
        this.candidateRepository = candidateRepository;
        this.resumeRepository = resumeRepository;
        this.companyMapper = companyMapper;
        this.candidateMapper = candidateMapper;
    }

    @Override
    @Transactional
    public CompanyResponse createCompany(CompanyRequest request) {
        Recruiter recruiter = getCurrentRecruiter();
        if (recruiter.getCompany() != null) {
            throw new BadRequestException("Recruiter already has a linked company profile");
        }

        String trimmedName = request.getName().trim();
        if (companyRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new DuplicateResourceException("A company with this name already exists");
        }

        Company company = new Company();
        companyMapper.applyRequest(request, company);
        Company savedCompany = companyRepository.save(company);

        recruiter.setCompany(savedCompany);
        recruiterRepository.save(recruiter);

        return companyMapper.toResponse(savedCompany);
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyResponse getMyCompany() {
        Recruiter recruiter = getCurrentRecruiter();
        Company company = requireCompany(recruiter);
        return companyMapper.toResponse(company);
    }

    @Override
    @Transactional
    public CompanyResponse updateMyCompany(CompanyRequest request) {
        Recruiter recruiter = getCurrentRecruiter();
        Company company = requireCompany(recruiter);

        String trimmedName = request.getName().trim();
        if (companyRepository.existsByNameIgnoreCaseAndIdNot(trimmedName, company.getId())) {
            throw new DuplicateResourceException("Another company with this name already exists");
        }

        companyMapper.applyRequest(request, company);
        return companyMapper.toResponse(companyRepository.save(company));
    }

    @Override
    @Transactional(readOnly = true)
    public RecruiterStatsResponse getMyStats() {
        Recruiter recruiter = getCurrentRecruiter();
        Long recruiterId = recruiter.getId();

        long totalJobs = jobRepository.countByRecruiterId(recruiterId);
        long openJobs = jobRepository.countByRecruiterIdAndStatus(recruiterId, JobStatus.OPEN);
        long totalApplications = applicationRepository.countByJobRecruiterId(recruiterId);
        long shortlisted = applicationRepository.countByJobRecruiterIdAndStatus(
                recruiterId, ApplicationStatus.SHORTLISTED);
        long scheduledInterviews = interviewRepository.countByScheduledByIdAndStatus(
                recruiterId, InterviewStatus.SCHEDULED);
        long selected = applicationRepository.countByJobRecruiterIdAndStatus(
                recruiterId, ApplicationStatus.SELECTED);

        return new RecruiterStatsResponse(
                totalJobs, openJobs, totalApplications, shortlisted, scheduledInterviews, selected);
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateProfileResponse getApplicantProfile(Long candidateId) {
        Recruiter recruiter = getCurrentRecruiter();
        Company company = requireCompany(recruiter);

        if (!applicationRepository.existsByCandidateIdAndJobCompanyId(candidateId, company.getId())) {
            throw new UnauthorizedOperationException(
                    "You can only view profiles of candidates who applied to your company");
        }

        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate", "id", candidateId));
        Resume activeResume = resumeRepository
                .findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(candidateId)
                .orElse(null);

        return candidateMapper.toProfileResponse(candidate, activeResume);
    }

    private Recruiter getCurrentRecruiter() {
        Long userId = SecurityUtils.getCurrentUserId();
        return recruiterRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
    }

    private Company requireCompany(Recruiter recruiter) {
        if (recruiter.getCompany() == null) {
            throw new ResourceNotFoundException("Company profile not found. Please create your company first.");
        }
        return recruiter.getCompany();
    }
}
