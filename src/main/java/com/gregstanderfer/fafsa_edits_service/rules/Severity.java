package com.gregstanderfer.fafsa_edits_service.rules;

/**
 * How serious a rule violation is.
 *
 * <p>An application is considered invalid only when it has at least one
 * {@link #ERROR}. {@link #WARNING}s are surfaced to the user but do not, on
 * their own, fail the application. Declared most-severe-first so the natural
 * enum ordering can be used to sort violations.
 */
public enum Severity {
    ERROR,
    WARNING
}
