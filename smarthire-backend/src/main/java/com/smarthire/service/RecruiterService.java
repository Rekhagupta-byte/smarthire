package com.smarthire.service;

import com.smarthire.dto.request.CompanyRequest;
import com.smarthire.dto.response.CandidateProfileResponse;
import com.smarthire.dto.response.CompanyResponse;
import com.smarthire.dto.response.RecruiterStatsResponse;

/**
 * Service contract for recruiter company management, metrics, and applicant profile viewing.
 */
public interface RecruiterService {

    CompanyResponse createCompany(CompanyRequest request);

    CompanyResponse getMyCompany();

    CompanyResponse updateMyCompany(CompanyRequest request);

    RecruiterStatsResponse getMyStats();

    CandidateProfileResponse getApplicantProfile(Long candidateId);
}
