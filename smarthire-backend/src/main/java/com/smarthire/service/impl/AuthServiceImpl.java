package com.smarthire.service.impl;

import com.smarthire.dto.request.ForgotPasswordRequest;
import com.smarthire.dto.request.LoginRequest;
import com.smarthire.dto.request.RegisterCandidateRequest;
import com.smarthire.dto.request.RegisterRecruiterRequest;
import com.smarthire.dto.request.ResetPasswordRequest;
import com.smarthire.dto.response.AuthResponse;
import com.smarthire.dto.response.UserSummaryResponse;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.PasswordResetToken;
import com.smarthire.entity.Recruiter;
import com.smarthire.entity.User;
import com.smarthire.enums.Role;
import com.smarthire.exception.BadRequestException;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.ResourceNotFoundException;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.PasswordResetTokenRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.repository.UserRepository;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.security.JwtService;
import com.smarthire.service.AuthService;
import com.smarthire.service.EmailService;
import com.smarthire.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Implements registration, JWT login, and SHA-256 hashed password reset workflows.
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final long RESET_TOKEN_VALIDITY_MINUTES = 15L;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final CandidateRepository candidateRepository;
    private final RecruiterRepository recruiterRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final String resetPasswordUrl;

    public AuthServiceImpl(
            UserRepository userRepository,
            CandidateRepository candidateRepository,
            RecruiterRepository recruiterRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            EmailService emailService,
            @Value("${app.frontend.reset-password-url}") String resetPasswordUrl) {
        this.userRepository = userRepository;
        this.candidateRepository = candidateRepository;
        this.recruiterRepository = recruiterRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.emailService = emailService;
        this.resetPasswordUrl = resetPasswordUrl;
    }

    @Override
    @Transactional
    public AuthResponse registerCandidate(RegisterCandidateRequest request) {
        User savedUser = createUser(
                request.getFullName(),
                request.getEmail(),
                request.getPassword(),
                Role.CANDIDATE
        );
        Candidate candidate = new Candidate(savedUser, trimToNull(request.getPhone()));
        candidateRepository.save(candidate);

        return buildAuthResponse(savedUser);
    }

    @Override
    @Transactional
    public AuthResponse registerRecruiter(RegisterRecruiterRequest request) {
        User savedUser = createUser(
                request.getFullName(),
                request.getEmail(),
                request.getPassword(),
                Role.RECRUITER
        );
        Recruiter recruiter = new Recruiter(
                savedUser,
                request.getDesignation().trim(),
                trimToNull(request.getPhone())
        );
        recruiterRepository.save(recruiter);

        return buildAuthResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userDetails.getId()));

        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token, UserSummaryResponse.from(user));
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        userRepository.findByEmailIgnoreCase(normalizedEmail).ifPresent(user -> {
            if (!user.isActive()) {
                return;
            }
            passwordResetTokenRepository.invalidateActiveTokensForUser(user.getId());

            String rawToken = generateSecureToken();
            String tokenHash = sha256Hex(rawToken);
            Instant expiresAt = Instant.now().plus(RESET_TOKEN_VALIDITY_MINUTES, ChronoUnit.MINUTES);

            PasswordResetToken resetToken = new PasswordResetToken(user, tokenHash, expiresAt);
            passwordResetTokenRepository.save(resetToken);

            String resetLink = resetPasswordUrl + "?token=" + rawToken;
            String subject = "SmartHire - Password Reset Request";
            String body = "Hello " + user.getFullName() + ",\n\n"
                    + "We received a request to reset your SmartHire password.\n"
                    + "Use the link below within " + RESET_TOKEN_VALIDITY_MINUTES + " minutes:\n"
                    + resetLink + "\n\n"
                    + "If you did not request this change, you can safely ignore this email.";
            emailService.sendEmail(user.getEmail(), subject, body);
        });
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String tokenHash = sha256Hex(request.getToken().trim());
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BadRequestException("Invalid or expired password reset token"));

        if (resetToken.isUsed() || resetToken.isExpired()) {
            throw new BadRequestException("Invalid or expired password reset token");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);
    }

    @Override
    @Transactional(readOnly = true)
    public UserSummaryResponse getCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return UserSummaryResponse.from(user);
    }

    private User createUser(String fullName, String rawEmail, String rawPassword, Role role) {
        String normalizedEmail = rawEmail.trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }
        User user = new User(
                fullName.trim(),
                normalizedEmail,
                passwordEncoder.encode(rawPassword),
                role
        );
        return userRepository.save(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token, UserSummaryResponse.from(user));
    }

    private String generateSecureToken() {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
