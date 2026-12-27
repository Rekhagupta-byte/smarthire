package com.smarthire.validator;

import com.smarthire.enums.ApplicationStatus;
import com.smarthire.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApplicationStatusTransitionValidatorTest {

    private final ApplicationStatusTransitionValidator validator =
            new ApplicationStatusTransitionValidator();

    @Test
    void shouldAllowValidPipelineTransitions() {
        assertDoesNotThrow(() -> validator.validateRecruiterTransition(
                ApplicationStatus.APPLIED, ApplicationStatus.UNDER_REVIEW));
        assertDoesNotThrow(() -> validator.validateRecruiterTransition(
                ApplicationStatus.UNDER_REVIEW, ApplicationStatus.SHORTLISTED));
        assertDoesNotThrow(() -> validator.validateRecruiterTransition(
                ApplicationStatus.SHORTLISTED, ApplicationStatus.INTERVIEW_SCHEDULED));
        assertDoesNotThrow(() -> validator.validateRecruiterTransition(
                ApplicationStatus.INTERVIEW_SCHEDULED, ApplicationStatus.SELECTED));
    }

    @Test
    void shouldRejectIllegalStageJumpFromAppliedToSelected() {
        assertThrows(BadRequestException.class, () -> validator.validateRecruiterTransition(
                ApplicationStatus.APPLIED, ApplicationStatus.SELECTED));
    }

    @Test
    void shouldRejectTransitionsFromTerminalStates() {
        assertThrows(BadRequestException.class, () -> validator.validateRecruiterTransition(
                ApplicationStatus.REJECTED, ApplicationStatus.SHORTLISTED));
        assertThrows(BadRequestException.class, () -> validator.validateRecruiterTransition(
                ApplicationStatus.WITHDRAWN, ApplicationStatus.UNDER_REVIEW));
    }

    @Test
    void shouldPreventCandidateWithdrawalAfterSelectionOrRejection() {
        assertDoesNotThrow(() -> validator.validateCandidateWithdrawal(ApplicationStatus.SHORTLISTED));
        assertThrows(BadRequestException.class,
                () -> validator.validateCandidateWithdrawal(ApplicationStatus.SELECTED));
        assertThrows(BadRequestException.class,
                () -> validator.validateCandidateWithdrawal(ApplicationStatus.REJECTED));
    }
}
