package com.gregstanderfer.fafsa_edits_service.rules;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;

import java.util.Optional;

/**
 * A single FAFSA edit (validation rule).
 *
 * <p>Each rule inspects an application and reports at most one violation.
 * Rules are stateless and side-effect free: they only read the application,
 * never modify it, which is why they can be applied in any order and in
 * parallel without coordination.
 *
 * <p>Conditional rules (e.g. "parent income is required when dependent") fold
 * naturally into this contract by returning {@link Optional#empty()} when they
 * do not apply &mdash; "does not apply" and "passed" both mean no violation.
 *
 * <p>Implementations must be null-safe. A rule should return empty (rather than
 * throw) when the field it inspects is absent, unless that absence is itself
 * the violation.
 */
public interface EditRule {

    /** Stable identifier for this rule, e.g. {@code "STUDENT_AGE"}. */
    String id();

    /** How serious a violation of this rule is. */
    Severity severity();

    /**
     * Evaluate the rule against an application.
     *
     * @return a {@link Violation} if the rule fails, otherwise empty
     */
    Optional<Violation> evaluate(FafsaApplication application);
}
