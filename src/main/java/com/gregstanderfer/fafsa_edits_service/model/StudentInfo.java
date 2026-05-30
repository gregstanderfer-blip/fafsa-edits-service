package com.gregstanderfer.fafsa_edits_service.model;

import java.time.LocalDate;

/**
 * Identifying information about the student submitting the application.
 */
public record StudentInfo(
        String firstName,
        String lastName,
        String ssn,
        LocalDate dateOfBirth) {
}
