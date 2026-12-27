package com.smarthire.service;

import com.smarthire.dto.request.CandidateProfileUpdateRequest;
import com.smarthire.dto.response.CandidateProfileResponse;
import com.smarthire.dto.response.ResumeResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service contract for candidate profile and PDF resume management.
 */
public interface CandidateService {

    CandidateProfileResponse getMyProfile();

    CandidateProfileResponse updateMyProfile(CandidateProfileUpdateRequest request);

    ResumeResponse uploadOrUpdateResume(MultipartFile file);

    ResumeResponse getMyActiveResume();

    ResumeDownloadResult downloadResume(Long resumeId);

    /**
     * Holds both the readable file Resource and original filename for Content-Disposition.
     */
    record ResumeDownloadResult(Resource resource, String originalFileName, String contentType) {
    }
}
