package com.gregstanderfer.fafsa_edits_service.model;

/**
 * A submitted FAFSA application. This is the request payload that edit rules
 * are applied to. Fields are intentionally nullable so that "missing" can be
 * distinguished from "present but invalid" when rules are evaluated.
 */
public record FafsaApplication(
        StudentInfo studentInfo,
        String dependencyStatus,
        String maritalStatus,
        SpouseInfo spouseInfo,
        Household household,
        Income income,
        String stateOfResidence) {

    private static final String DEPENDENT = "dependent";

    /**
     * Whether the student is a dependent. Parent information (income, etc.) is
     * only relevant when this is true. Matched case-insensitively and trimmed so
     * the interpretation of "dependent" lives in one place rather than being
     * re-derived in each rule.
     */
    public boolean isDependent() {
        return dependencyStatus != null && DEPENDENT.equalsIgnoreCase(dependencyStatus.trim());
    }
}
