package com.smarthire.mapper;

import com.smarthire.dto.request.JobRequest;
import com.smarthire.dto.response.JobResponse;
import com.smarthire.entity.Job;
import com.smarthire.entity.JobSkill;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Maps Job entities and JobRequest payloads.
 */
@Component
public class JobMapper {

    public JobResponse toResponse(Job job) {
        JobResponse response = new JobResponse();
        response.setId(job.getId());
        response.setCompanyId(job.getCompany().getId());
        response.setCompanyName(job.getCompany().getName());
        response.setCompanyLocation(job.getCompany().getLocation());
        response.setRecruiterId(job.getRecruiter().getId());
        response.setPostedByName(job.getRecruiter().getUser().getFullName());
        response.setTitle(job.getTitle());
        response.setDescription(job.getDescription());
        response.setLocation(job.getLocation());
        response.setEmploymentType(job.getEmploymentType());
        response.setMinExperience(job.getMinExperience());
        response.setMaxExperience(job.getMaxExperience());
        response.setMinSalary(job.getMinSalary());
        response.setMaxSalary(job.getMaxSalary());
        response.setVacancies(job.getVacancies());
        response.setApplicationDeadline(job.getApplicationDeadline());
        response.setStatus(job.getStatus());
        List<String> skillNames = job.getSkills().stream()
                .map(JobSkill::getSkillName)
                .toList();
        response.setSkills(skillNames);
        response.setPostedAt(job.getPostedAt());
        return response;
    }

    public void applyRequest(JobRequest request, Job job) {
        job.setTitle(request.getTitle().trim());
        job.setDescription(request.getDescription().trim());
        job.setLocation(request.getLocation().trim());
        job.setEmploymentType(request.getEmploymentType());
        job.setMinExperience(request.getMinExperience());
        job.setMaxExperience(request.getMaxExperience());
        job.setMinSalary(request.getMinSalary());
        job.setMaxSalary(request.getMaxSalary());
        job.setVacancies(request.getVacancies());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.replaceSkills(request.getSkills());
    }
}
