package com.smarthire.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smarthire.config.CorsConfig;
import com.smarthire.config.SecurityConfig;
import com.smarthire.dto.request.LoginRequest;
import com.smarthire.dto.request.RegisterCandidateRequest;
import com.smarthire.dto.response.AdminDashboardStatsResponse;
import com.smarthire.dto.response.AuthResponse;
import com.smarthire.dto.response.UserSummaryResponse;
import com.smarthire.enums.Role;
import com.smarthire.exception.DuplicateResourceException;
import com.smarthire.exception.GlobalExceptionHandler;
import com.smarthire.security.AuthenticationEntryPointImpl;
import com.smarthire.security.CustomUserDetailsService;
import com.smarthire.security.JwtService;
import com.smarthire.service.AdminService;
import com.smarthire.service.AuthService;
import com.smarthire.service.JobService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, AdminController.class, JobController.class})
@Import({SecurityConfig.class, CorsConfig.class, AuthenticationEntryPointImpl.class, GlobalExceptionHandler.class})
@TestPropertySource(properties = {"app.cors.allowed-origins=http://localhost:5173"})
class AuthAndSecurityControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private AuthService authService;
    @MockBean private AdminService adminService;
    @MockBean private JobService jobService;
    @MockBean private JwtService jwtService;
    @MockBean private CustomUserDetailsService userDetailsService;

    @Test
    void shouldRegisterCandidateSuccessfully() throws Exception {
        RegisterCandidateRequest request = new RegisterCandidateRequest();
        request.setFullName("Rohan Verma");
        request.setEmail("rohan@example.com");
        request.setPassword("Password@123");

        UserSummaryResponse summary = new UserSummaryResponse(
                1L, "Rohan Verma", "rohan@example.com", Role.CANDIDATE, true, Instant.now());
        when(authService.registerCandidate(any())).thenReturn(new AuthResponse("jwt-token", summary));

        mockMvc.perform(post("/api/v1/auth/register/candidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").value("jwt-token"))
                .andExpect(jsonPath("$.data.user.role").value("CANDIDATE"));
    }

    @Test
    void shouldReturn400WhenRegisterValidationFails() throws Exception {
        RegisterCandidateRequest invalid = new RegisterCandidateRequest();
        invalid.setFullName("R");
        invalid.setEmail("not-an-email");
        invalid.setPassword("weak");

        mockMvc.perform(post("/api/v1/auth/register/candidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.data.email").exists())
                .andExpect(jsonPath("$.data.password").exists());
    }

    @Test
    void shouldReturn409WhenEmailAlreadyRegistered() throws Exception {
        RegisterCandidateRequest request = new RegisterCandidateRequest();
        request.setFullName("Rohan Verma");
        request.setEmail("rohan@example.com");
        request.setPassword("Password@123");

        when(authService.registerCandidate(any()))
                .thenThrow(new DuplicateResourceException("An account with this email already exists"));

        mockMvc.perform(post("/api/v1/auth/register/candidate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setEmail("rohan@example.com");
        request.setPassword("Password@123");

        UserSummaryResponse summary = new UserSummaryResponse(
                1L, "Rohan Verma", "rohan@example.com", Role.CANDIDATE, true, Instant.now());
        when(authService.login(any())).thenReturn(new AuthResponse("jwt-token", summary));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("jwt-token"));
    }

    @Test
    void shouldReturn401ForProtectedEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @WithMockUser(roles = "CANDIDATE")
    void shouldReturn403WhenCandidateCallsAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/v1/admin/dashboard"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowAdminToViewDashboard() throws Exception {
        AdminDashboardStatsResponse stats = new AdminDashboardStatsResponse();
        stats.setTotalUsers(12);
        when(adminService.getDashboardStats()).thenReturn(stats);

        mockMvc.perform(get("/api/v1/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalUsers").value(12));
    }
}
