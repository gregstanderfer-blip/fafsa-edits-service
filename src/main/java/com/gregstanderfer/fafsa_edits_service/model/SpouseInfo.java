package com.gregstanderfer.fafsa_edits_service.model;

/**
 * Spouse information, only expected when the student's marital status is "married".
 */
public record SpouseInfo(
        String firstName,
        String lastName,
        String ssn) {
}
