package com.smarthire.mapper;

import com.smarthire.dto.request.CompanyRequest;
import com.smarthire.dto.response.CompanyResponse;
import com.smarthire.entity.Company;
import org.springframework.stereotype.Component;

/**
 * Maps Company entities and requests cleanly.
 */
@Component
public class CompanyMapper {

    public CompanyResponse toResponse(Company company) {
        CompanyResponse response = new CompanyResponse();
        response.setId(company.getId());
        response.setName(company.getName());
        response.setIndustry(company.getIndustry());
        response.setWebsite(company.getWebsite());
        response.setLocation(company.getLocation());
        response.setCompanySize(company.getCompanySize());
        response.setDescription(company.getDescription());
        response.setVerified(company.isVerified());
        response.setCreatedAt(company.getCreatedAt());
        return response;
    }

    public void applyRequest(CompanyRequest request, Company company) {
        company.setName(request.getName().trim());
        company.setIndustry(trimToNull(request.getIndustry()));
        company.setWebsite(trimToNull(request.getWebsite()));
        company.setLocation(request.getLocation().trim());
        company.setCompanySize(trimToNull(request.getCompanySize()));
        company.setDescription(trimToNull(request.getDescription()));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
