package com.smarthire.repository;

import com.smarthire.entity.Application;
import com.smarthire.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for job applications and recruitment stage queries.
 */
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByJobIdAndCandidateId(Long jobId, Long candidateId);

    boolean existsByJobId(Long jobId);

    boolean existsByCandidateIdAndJobCompanyId(Long candidateId, Long companyId);

    boolean existsByResumeIdAndJobCompanyId(Long resumeId, Long companyId);

    Page<Application> findByCandidateId(Long candidateId, Pageable pageable);

    Page<Application> findByJobId(Long jobId, Pageable pageable);

    Page<Application> findByJobIdAndStatus(Long jobId, ApplicationStatus status, Pageable pageable);

    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);

    long countByJobRecruiterId(Long recruiterId);

    long countByJobRecruiterIdAndStatus(Long recruiterId, ApplicationStatus status);

    long countByStatus(ApplicationStatus status);
}
