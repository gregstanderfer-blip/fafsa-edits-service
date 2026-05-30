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
}
