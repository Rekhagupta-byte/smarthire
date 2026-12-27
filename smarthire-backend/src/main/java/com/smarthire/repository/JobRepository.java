package com.smarthire.repository;

import com.smarthire.entity.Job;
import com.smarthire.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

/**
 * Spring Data JPA repository for Job postings and dynamic specification-based search.
 */
public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    Page<Job> findByRecruiterId(Long recruiterId, Pageable pageable);

    Page<Job> findByRecruiterIdAndStatus(Long recruiterId, JobStatus status, Pageable pageable);

    Page<Job> findByStatus(JobStatus status, Pageable pageable);

    long countByRecruiterId(Long recruiterId);

    long countByRecruiterIdAndStatus(Long recruiterId, JobStatus status);

    long countByStatus(JobStatus status);

    @Modifying
    @Query("UPDATE Job j SET j.status = com.smarthire.enums.JobStatus.EXPIRED "
            + "WHERE j.status = com.smarthire.enums.JobStatus.OPEN AND j.applicationDeadline < :today")
    int markExpiredJobs(@Param("today") LocalDate today);
}
