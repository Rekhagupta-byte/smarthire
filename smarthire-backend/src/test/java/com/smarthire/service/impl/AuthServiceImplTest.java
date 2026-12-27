package com.smarthire.service.impl;

import com.smarthire.dto.request.RegisterCandidateRequest;
import com.smarthire.dto.response.AuthResponse;
import com.smarthire.entity.Candidate;
import com.smarthire.entity.User;
import com.smarthire.enums.Role;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.repository.CandidateRepository;
import com.smarthire.repository.PasswordResetTokenRepository;
import com.smarthire.repository.RecruiterRepository;
import com.smarthire.repository.UserRepository;
import com.smarthire.security.CustomUserDetails;
import com.smarthire.security.JwtService;
import com.smarthire.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private RecruiterRepository recruiterRepository;
    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private EmailService emailService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(
                userRepository,
                candidateRepository,
                recruiterRepository,
                passwordResetTokenRepository,
                passwordEncoder,
                authenticationManager,
                jwtService,
                emailService,
                "http://localhost:5173/reset-password"
        );
    }

    @Test
    void registersCandidateAndReturnsJwt() {
        RegisterCandidateRequest request = new RegisterCandidateRequest();
        request.setFullName("Priya Iyer");
        request.setEmail("Priya.Iyer@Example.com");
        request.setPassword("Secret@123");
        request.setPhone("+91-9822222222");

        when(userRepository.existsByEmailIgnoreCase("priya.iyer@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Secret@123")).thenReturn("$2a$10$encodedHash");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User user = inv.getArgument(0);
            user.setId(5L);
            return user;
        });
        when(jwtService.generateToken(any(CustomUserDetails.class))).thenReturn("jwt-token-123");

        AuthResponse response = authService.registerCandidate(request);

        assertThat(response.getAccessToken()).isEqualTo("jwt-token-123");
        assertThat(response.getUser().getEmail()).isEqualTo("priya.iyer@example.com");
        assertThat(response.getUser().getRole()).isEqualTo(Role.CANDIDATE);
        verify(candidateRepository).save(any(Candidate.class));
    }

    @Test
    void rejectsDuplicateEmailRegistration() {
        RegisterCandidateRequest request = new RegisterCandidateRequest();
        request.setFullName("Priya Iyer");
        request.setEmail("existing@example.com");
        request.setPassword("Secret@123");

        when(userRepository.existsByEmailIgnoreCase("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registerCandidate(request))
                .isInstanceOf(DuplicateResourceException.class);
    }
}
