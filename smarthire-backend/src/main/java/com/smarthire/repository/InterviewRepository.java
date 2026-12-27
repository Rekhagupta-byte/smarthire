package com.smarthire.repository;

import com.smarthire.entity.Interview;
import com.smarthire.enums.InterviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for interview schedules and feedback.
 */
public interface InterviewRepository extends JpaRepository<Interview, Long> {

    Page<Interview> findByApplicationCandidateId(Long candidateId, Pageable pageable);

    Page<Interview> findByScheduledById(Long recruiterId, Pageable pageable);

    Page<Interview> findByScheduledByIdAndStatus(Long recruiterId, InterviewStatus status, Pageable pageable);

    long countByScheduledByIdAndStatus(Long recruiterId, InterviewStatus status);
}
