package com.smarthire.repository;

import com.smarthire.entity.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA repository for Candidate profile persistence.
 */
public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    Optional<Candidate> findByUserId(Long userId);

    Optional<Candidate> findByUserEmailIgnoreCase(String email);
}
