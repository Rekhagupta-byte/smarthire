package com.smarthire.mapper;

import com.smarthire.dto.response.CandidateProfileResponse;
import com.smarthire.dto.response.ResumeResponse;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Resume;
import org.springframework.stereotype.Component;

/**
 * Maps Candidate and Resume entities into safe API response DTOs.
 */
@Component
public class CandidateMapper {

    public ResumeResponse toResumeResponse(Resume resume) {
        if (resume == null) {
            return null;
        }
        return new ResumeResponse(
                resume.getId(),
                resume.getOriginalFileName(),
                resume.getContentType(),
                resume.getFileSizeBytes(),
                resume.isActive(),
                resume.getUploadedAt()
        );
    }

    public CandidateProfileResponse toProfileResponse(Candidate candidate, Resume activeResume) {
        CandidateProfileResponse response = new CandidateProfileResponse();
        response.setId(candidate.getId());
        response.setUserId(candidate.getUser().getId());
        response.setFullName(candidate.getUser().getFullName());
        response.setEmail(candidate.getUser().getEmail());
        response.setPhone(candidate.getPhone());
        response.setLocation(candidate.getLocation());
        response.setHeadline(candidate.getHeadline());
        response.setSummary(candidate.getSummary());
        response.setTotalExperienceYears(candidate.getTotalExperienceYears());
        response.setSkills(candidate.getSkills());
        response.setEducation(candidate.getEducation());
        response.setWorkExperience(candidate.getWorkExperience());
        response.setLinkedinUrl(candidate.getLinkedinUrl());
        response.setGithubUrl(candidate.getGithubUrl());
        response.setActiveResume(toResumeResponse(activeResume));
        response.setUpdatedAt(candidate.getUpdatedAt());
        return response;
    }
}
