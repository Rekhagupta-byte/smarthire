package com.smarthire.validator;

import com.smarthire.enums.ApplicationStatus;
import com.smarthire.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * Enforces legal recruitment pipeline transitions for job applications.
 * Uses a lookup table so allowed paths are explicit and easy to audit.
 */
@Component
public class ApplicationStatusTransitionValidator {

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED_RECRUITER_TRANSITIONS =
            new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED_RECRUITER_TRANSITIONS.put(
                ApplicationStatus.APPLIED,
                Set.of(ApplicationStatus.UNDER_REVIEW, ApplicationStatus.SHORTLISTED, ApplicationStatus.REJECTED)
        );
        ALLOWED_RECRUITER_TRANSITIONS.put(
                ApplicationStatus.UNDER_REVIEW,
                Set.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.REJECTED)
        );
        ALLOWED_RECRUITER_TRANSITIONS.put(
                ApplicationStatus.SHORTLISTED,
                Set.of(ApplicationStatus.INTERVIEW_SCHEDULED, ApplicationStatus.REJECTED)
        );
        ALLOWED_RECRUITER_TRANSITIONS.put(
                ApplicationStatus.INTERVIEW_SCHEDULED,
                Set.of(ApplicationStatus.INTERVIEW_SCHEDULED, ApplicationStatus.SELECTED, ApplicationStatus.REJECTED)
        );
        ALLOWED_RECRUITER_TRANSITIONS.put(ApplicationStatus.SELECTED, Set.of());
        ALLOWED_RECRUITER_TRANSITIONS.put(ApplicationStatus.REJECTED, Set.of());
        ALLOWED_RECRUITER_TRANSITIONS.put(ApplicationStatus.WITHDRAWN, Set.of());
    }

    public void validateRecruiterTransition(ApplicationStatus current, ApplicationStatus target) {
        if (target == null) {
            throw new BadRequestException("Target application status is required");
        }
        if (target == ApplicationStatus.WITHDRAWN) {
            throw new BadRequestException("Recruiters cannot mark an application as WITHDRAWN");
        }
        Set<ApplicationStatus> allowedTargets = ALLOWED_RECRUITER_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowedTargets.contains(target)) {
            throw new BadRequestException(String.format(
                    "Invalid status transition from %s to %s", current, target));
        }
    }

    public void validateCandidateWithdrawal(ApplicationStatus current) {
        if (current.isTerminal()) {
            throw new BadRequestException(
                    "Cannot withdraw an application that is already " + current);
        }
    }
}
