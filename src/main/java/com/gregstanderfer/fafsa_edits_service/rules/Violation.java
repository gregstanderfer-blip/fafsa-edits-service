package com.gregstanderfer.fafsa_edits_service.rules;

/**
 * A single failed edit rule.
 *
 * @param ruleId   stable identifier of the rule that failed (e.g. "STUDENT_AGE")
 * @param severity how serious the violation is
 * @param message  human-readable explanation of what is wrong and how to fix it
 */
public record Violation(
        String ruleId,
        Severity severity,
        String message) {
}
