package com.smarthire.service;

import com.smarthire.dto.request.ForgotPasswordRequest;
import com.smarthire.dto.request.LoginRequest;
import com.smarthire.dto.request.RegisterCandidateRequest;
import com.smarthire.dto.request.RegisterRecruiterRequest;
import com.smarthire.dto.request.ResetPasswordRequest;
import com.smarthire.dto.response.AuthResponse;
import com.smarthire.dto.response.UserSummaryResponse;

/**
 * Service contract for user registration, authentication, and password recovery.
 */
public interface AuthService {

    AuthResponse registerCandidate(RegisterCandidateRequest request);

    AuthResponse registerRecruiter(RegisterRecruiterRequest request);

    AuthResponse login(LoginRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    UserSummaryResponse getCurrentUser();
}
