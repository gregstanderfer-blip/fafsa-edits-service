package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.rules.EditRule;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * State of legal residence must be a valid FAFSA state code.
 *
 * <p>Uses the full federal code set rather than just the 50 states, because the
 * field is a FAFSA state of legal residence: it legitimately includes the
 * District of Columbia, the territories and freely associated states, and the
 * military (APO/FPO) codes for armed-forces members abroad.
 *
 * <p>The codes are held in a {@link Set} so validation is a constant-time
 * membership check. Input is trimmed and upper-cased before lookup, so "ca" is
 * accepted &mdash; consistent with how the other rules normalise formatting
 * before judging the value. This rule owns the field, so a missing value is a
 * required-field violation.
 */
@Component
public class StateCodeRule implements EditRule {

    private static final Set<String> VALID_CODES = Set.of(
            // 50 states
            "AL", "AK", "AZ", "AR", "CA", "CO", "CT", "DE", "FL", "GA",
            "HI", "ID", "IL", "IN", "IA", "KS", "KY", "LA", "ME", "MD",
            "MA", "MI", "MN", "MS", "MO", "MT", "NE", "NV", "NH", "NJ",
            "NM", "NY", "NC", "ND", "OH", "OK", "OR", "PA", "RI", "SC",
            "SD", "TN", "TX", "UT", "VT", "VA", "WA", "WV", "WI", "WY",
            // District of Columbia
            "DC",
            // Territories and freely associated states
            "AS", "FM", "GU", "MH", "MP", "PW", "PR", "VI",
            // Military (armed forces) codes
            "AA", "AE", "AP");

    @Override
    public String id() {
        return "STATE_CODE";
    }

    @Override
    public Severity severity() {
        return Severity.ERROR;
    }

    @Override
    public Optional<Violation> evaluate(FafsaApplication application) {
        String state = application.stateOfResidence();
        if (state == null || state.isBlank()) {
            return Optional.of(new Violation(
                    id(),
                    severity(),
                    "State of legal residence is required."));
        }

        String normalized = state.trim().toUpperCase(Locale.ROOT);
        if (!VALID_CODES.contains(normalized)) {
            return Optional.of(new Violation(
                    id(),
                    severity(),
                    "State of legal residence must be a valid U.S. state, territory, or military code."));
        }
        return Optional.empty();
    }
}
