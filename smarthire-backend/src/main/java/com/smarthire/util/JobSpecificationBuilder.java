package com.smarthire.util;

import com.smarthire.entity.Company;
import com.smarthire.entity.Job;
import com.smarthire.entity.JobSkill;
import com.smarthire.enums.EmploymentType;
import com.smarthire.enums.JobStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Builds dynamic JPA Specifications for searching and filtering open jobs
 * without writing error-prone string-concatenated SQL queries.
 */
public final class JobSpecificationBuilder {

    private JobSpecificationBuilder() {
    }

    public static Specification<Job> buildOpenJobSearch(
            String keyword,
            String location,
            EmploymentType employmentType,
            Integer experience,
            BigDecimal minSalary,
            String skill) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Public job search only returns active, non-expired OPEN jobs
            predicates.add(cb.equal(root.get("status"), JobStatus.OPEN));
            predicates.add(cb.greaterThanOrEqualTo(root.get("applicationDeadline"), LocalDate.now()));

            if (hasText(keyword)) {
                String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
                Join<Job, Company> companyJoin = root.join("company", JoinType.INNER);
                Predicate titleMatch = cb.like(cb.lower(root.get("title")), pattern);
                Predicate descMatch = cb.like(cb.lower(root.get("description")), pattern);
                Predicate companyMatch = cb.like(cb.lower(companyJoin.get("name")), pattern);
                predicates.add(cb.or(titleMatch, descMatch, companyMatch));
            }

            if (hasText(location)) {
                String locPattern = "%" + location.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.like(cb.lower(root.get("location")), locPattern));
            }

            if (employmentType != null) {
                predicates.add(cb.equal(root.get("employmentType"), employmentType));
            }

            if (experience != null && experience >= 0) {
                predicates.add(cb.lessThanOrEqualTo(root.get("minExperience"), experience));
                predicates.add(cb.greaterThanOrEqualTo(root.get("maxExperience"), experience));
            }

            if (minSalary != null && minSalary.compareTo(BigDecimal.ZERO) > 0) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("maxSalary"), minSalary));
            }

            if (hasText(skill)) {
                String skillPattern = "%" + skill.trim().toLowerCase(Locale.ROOT) + "%";
                Join<Job, JobSkill> skillJoin = root.join("skills", JoinType.INNER);
                predicates.add(cb.like(cb.lower(skillJoin.get("skillName")), skillPattern));
                if (query != null) {
                    query.distinct(true);
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
