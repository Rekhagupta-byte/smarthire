package com.smarthire.service.impl;

import com.smarthire.dto.request.CandidateProfileUpdateRequest;
import com.smarthire.dto.response.CandidateProfileResponse;
import com.smarthire.dto.response.ResumeResponse;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.Recruiter;
import com.smarthire.entity.Resume;
import com.smarthire.entity.User;
import com.smarthire.enums.Role;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.exception.UnauthorizedOperationException;
import com.smarthire.mapper.CandidateMapper;
import com.smarthire.repository.ApplicationRepository;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.repository.ResumeRepository;
import com.smarthire.service.CandidateService;
import com.smarthire.service.FileStorageService;
import com.smarthire.util.SecurityUtils;
import com.smarthire.validator.PdfFileValidator;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * Implements candidate profile management and secure PDF resume uploads/downloads.
 */
@Service
public class CandidateServiceImpl implements CandidateService {

    private final CandidateRepository candidateRepository;
    private final ResumeRepository resumeRepository;
    private final RecruiterRepository recruiterRepository;
    private final ApplicationRepository applicationRepository;
    private final FileStorageService fileStorageService;
    private final PdfFileValidator pdfFileValidator;
    private final CandidateMapper candidateMapper;

    public CandidateServiceImpl(
            CandidateRepository candidateRepository,
            ResumeRepository resumeRepository,
            RecruiterRepository recruiterRepository,
            ApplicationRepository applicationRepository,
            FileStorageService fileStorageService,
            PdfFileValidator pdfFileValidator,
            CandidateMapper candidateMapper) {
        this.candidateRepository = candidateRepository;
        this.resumeRepository = resumeRepository;
        this.recruiterRepository = recruiterRepository;
        this.applicationRepository = applicationRepository;
        this.fileStorageService = fileStorageService;
        this.pdfFileValidator = pdfFileValidator;
        this.candidateMapper = candidateMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public CandidateProfileResponse getMyProfile() {
        Candidate candidate = getCurrentCandidate();
        Resume activeResume = resumeRepository
                .findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(candidate.getId())
                .orElse(null);
        return candidateMapper.toProfileResponse(candidate, activeResume);
    }

    @Override
    @Transactional
    public CandidateProfileResponse updateMyProfile(CandidateProfileUpdateRequest request) {
        Candidate candidate = getCurrentCandidate();
        User user = candidate.getUser();

        user.setFullName(request.getFullName().trim());
        candidate.setPhone(trimToNull(request.getPhone()));
        candidate.setLocation(trimToNull(request.getLocation()));
        candidate.setHeadline(trimToNull(request.getHeadline()));
        candidate.setSummary(trimToNull(request.getSummary()));
        candidate.setTotalExperienceYears(request.getTotalExperienceYears());
        candidate.setSkills(request.getSkills() != null ? request.getSkills() : new ArrayList<>());
        candidate.setEducation(request.getEducation() != null ? request.getEducation() : new ArrayList<>());
        candidate.setWorkExperience(request.getWorkExperience() != null ? request.getWorkExperience() : new ArrayList<>());
        candidate.setLinkedinUrl(trimToNull(request.getLinkedinUrl()));
        candidate.setGithubUrl(trimToNull(request.getGithubUrl()));

        Candidate saved = candidateRepository.save(candidate);
        Resume activeResume = resumeRepository
                .findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(saved.getId())
                .orElse(null);
        return candidateMapper.toProfileResponse(saved, activeResume);
    }

    @Override
    @Transactional
    public ResumeResponse uploadOrUpdateResume(MultipartFile file) {
        pdfFileValidator.validate(file);
        Candidate candidate = getCurrentCandidate();

        // Deactivate older resumes while keeping rows intact for past applications
        List<Resume> existingActive = resumeRepository.findByCandidateIdAndActiveTrue(candidate.getId());
        for (Resume oldResume : existingActive) {
            oldResume.setActive(false);
        }
        resumeRepository.saveAll(existingActive);

        String storedFileName = fileStorageService.storeResume(file, candidate.getId());
        String filePath = fileStorageService.resolveFilePath(storedFileName);

        Resume newResume = new Resume(
                candidate,
                file.getOriginalFilename(),
                storedFileName,
                filePath,
                "application/pdf",
                file.getSize()
        );
        Resume saved = resumeRepository.save(newResume);
        return candidateMapper.toResumeResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeResponse getMyActiveResume() {
        Candidate candidate = getCurrentCandidate();
        Resume activeResume = resumeRepository
                .findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(candidate.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No active resume uploaded yet"));
        return candidateMapper.toResumeResponse(activeResume);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumeDownloadResult downloadResume(Long resumeId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume", "id", resumeId));

        verifyResumeDownloadAccess(resume);

        Resource resource = fileStorageService.loadResumeAsResource(resume.getStoredFileName());
        return new ResumeDownloadResult(resource, resume.getOriginalFileName(), resume.getContentType());
    }

    private void verifyResumeDownloadAccess(Resume resume) {
        Role role = SecurityUtils.getCurrentUserRole();
        Long userId = SecurityUtils.getCurrentUserId();

        if (role == Role.ADMIN) {
            return;
        }
        if (role == Role.CANDIDATE) {
            if (!resume.getCandidate().getUser().getId().equals(userId)) {
                throw new UnauthorizedOperationException("You can only download your own resume");
            }
            return;
        }
        if (role == Role.RECRUITER) {
            Recruiter recruiter = recruiterRepository.findByUserId(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found"));
            if (recruiter.getCompany() == null || !applicationRepository.existsByResumeIdAndJobCompanyId(
                    resume.getId(), recruiter.getCompany().getId())) {
                throw new UnauthorizedOperationException(
                        "You can only download resumes submitted to your company's jobs");
            }
            return;
        }
        throw new UnauthorizedOperationException("Access denied");
    }

    private Candidate getCurrentCandidate() {
        Long userId = SecurityUtils.getCurrentUserId();
        return candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
