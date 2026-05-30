package com.gregstanderfer.fafsa_edits_service.model;

/**
 * Household composition figures used by household-logic edits.
 */
public record Household(
        Integer numberInHousehold,
        Integer numberInCollege) {
}
