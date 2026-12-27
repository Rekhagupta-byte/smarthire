package com.smarthire.controller;

import com.smarthire.dto.response.JobResponse;
import com.smarthire.dto.response.PagedResponse;
import com.smarthire.enums.EmploymentType;
import com.smarthire.enums.JobStatus;
import com.smarthire.exception.GlobalExceptionHandler;
import com.smarthire.service.JobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class JobControllerTest {

    @Mock
    private JobService jobService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new JobController(jobService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void searchesOpenJobsAndClampsPagination() throws Exception {
        JobResponse job = new JobResponse();
        job.setId(1L);
        job.setTitle("Java Full Stack Developer");
        job.setStatus(JobStatus.OPEN);
        job.setEmploymentType(EmploymentType.FULL_TIME);

        PagedResponse<JobResponse> page = new PagedResponse<>(List.of(job), 0, 100, 1, 1, true, true);
        when(jobService.searchOpenJobs(
                eq("Java"),
                isNull(),
                eq(EmploymentType.FULL_TIME),
                isNull(),
                eq(new BigDecimal("500000")),
                isNull(),
                eq(0),
                eq(100),
                eq("postedAt"),
                eq("desc")))
                .thenReturn(page);

        mockMvc.perform(get("/api/v1/jobs")
                        .param("keyword", "Java")
                        .param("employmentType", "FULL_TIME")
                        .param("minSalary", "500000")
                        .param("page", "-5")
                        .param("size", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].title").value("Java Full Stack Developer"))
                .andExpect(jsonPath("$.data.totalElements").value(1));

        verify(jobService).searchOpenJobs(
                eq("Java"), isNull(), eq(EmploymentType.FULL_TIME), isNull(),
                eq(new BigDecimal("500000")), isNull(), eq(0), eq(100), eq("postedAt"), eq("desc"));
    }
}
