package com.smarthire.repository;

import com.smarthire.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for candidate PDF resume metadata.
 */
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    Optional<Resume> findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(Long candidateId);

    List<Resume> findByCandidateIdAndActiveTrue(Long candidateId);
}
