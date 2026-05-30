package com.gregstanderfer.fafsa_edits_service.api;

import java.util.List;

/**
 * The result of applying edit rules to an application.
 *
 * @param success    true when no violations were found
 * @param violations the list of failed rules (empty when success is true)
 */
public record ValidationResult(
        boolean success,
        List<Violation> violations) {

    /** Convenience factory for a clean application with no violations. */
    public static ValidationResult ok() {
        return new ValidationResult(true, List.of());
    }
}
