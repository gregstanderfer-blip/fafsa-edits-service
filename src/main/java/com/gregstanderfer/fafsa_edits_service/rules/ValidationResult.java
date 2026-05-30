package com.gregstanderfer.fafsa_edits_service.rules;

import java.util.List;

/**
 * The result of applying every edit rule to an application.
 *
 * @param success    true when there are no ERROR-severity violations
 * @param violations all violations found, sorted most-severe-first (empty when clean)
 */
public record ValidationResult(
        boolean success,
        List<Violation> violations) {

    /** Convenience factory for a clean application with no violations. */
    public static ValidationResult ok() {
        return new ValidationResult(true, List.of());
    }
}
