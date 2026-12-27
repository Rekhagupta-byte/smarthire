package com.smarthire.service.impl;

import com.smarthire.dto.response.AdminDashboardStatsResponse;
import com.smarthire.dto.response.ApplicationResponse;
import com.smarthire.dto.response.CompanyResponse;
import com.smarthire.dto.response.JobResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.dto.response.UserSummaryResponse;
import com.smarthire.entity.Application;
import com.smarthire.entity.Job;
import com.smarthire.entity.User;
import com.smarthire.enums.ApplicationStatus;
import com.smarthire.enums.JobStatus;
import com.smarthire.enums.Role;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.mapper.ApplicationMapper;
import com.smarthire.mapper.CompanyMapper;
import com.smarthire.mapper.JobMapper;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.CompanyRepository;
import com.smarthire.repository.JobRepository;
import com.smarthire.repository.UserRepository;
import com.smarthire.service.AdminService;
import com.smarthire.util.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements Administrator platform oversight, statistics, and user moderation.
 */
@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final CompanyMapper companyMapper;
    private final JobMapper jobMapper;
    private final ApplicationMapper applicationMapper;

    public AdminServiceImpl(
            UserRepository userRepository,
            CompanyRepository companyRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository,
            CompanyMapper companyMapper,
            JobMapper jobMapper,
            ApplicationMapper applicationMapper) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.companyMapper = companyMapper;
        this.jobMapper = jobMapper;
        this.applicationMapper = applicationMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardStatsResponse getDashboardStats() {
        AdminDashboardStatsResponse stats = new AdminDashboardStatsResponse();
        stats.setTotalUsers(userRepository.count());
        stats.setActiveUsers(userRepository.countByActiveTrue());
        stats.setTotalCandidates(userRepository.countByRole(Role.CANDIDATE));
        stats.setTotalRecruiters(userRepository.countByRole(Role.RECRUITER));
        stats.setTotalCompanies(companyRepository.count());
        stats.setTotalJobs(jobRepository.count());
        stats.setOpenJobs(jobRepository.countByStatus(JobStatus.OPEN));
        stats.setTotalApplications(applicationRepository.count());
        stats.setSelectedApplications(applicationRepository.countByStatus(ApplicationStatus.SELECTED));
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserSummaryResponse> getAllUsers(Role role, Boolean active, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> users;
        if (role != null && active != null) {
            users = userRepository.findByRoleAndActive(role, active, pageable);
        } else if (role != null) {
            users = userRepository.findByRole(role, pageable);
        } else if (active != null) {
            users = userRepository.findByActive(active, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }
        return PagedResponse.from(users.map(UserSummaryResponse::from));
    }

    @Override
    @Transactional
    public UserSummaryResponse updateUserStatus(Long userId, boolean active) {
        if (userId.equals(SecurityUtils.getCurrentUserId()) && !active) {
            throw new BadRequestException("Administrators cannot suspend their own account");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        user.setActive(active);
        return UserSummaryResponse.from(userRepository.save(user));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CompanyResponse> getAllCompanies(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PagedResponse.from(companyRepository.findAll(pageable).map(companyMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<JobResponse> getAllJobs(JobStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "postedAt"));
        Page<Job> jobs = (status != null)
                ? jobRepository.findByStatus(status, pageable)
                : jobRepository.findAll(pageable);
        return PagedResponse.from(jobs.map(jobMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ApplicationResponse> getAllApplications(ApplicationStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "appliedAt"));
        Page<Application> apps = (status != null)
                ? applicationRepository.findByStatus(status, pageable)
                : applicationRepository.findAll(pageable);
        return PagedResponse.from(apps.map(applicationMapper::toResponse));
    }
}
