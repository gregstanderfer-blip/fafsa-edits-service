package com.gregstanderfer.fafsa_edits_service.api;

/**
 * A single failed edit rule. For this first slice it carries just enough to be
 * meaningful; severity and field-level detail will be added with the rule engine.
 */
public record Violation(
        String ruleId,
        String message) {
}
