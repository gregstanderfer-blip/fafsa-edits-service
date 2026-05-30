package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.model.StudentInfo;
import com.gregstanderfer.fafsa_edits_service.rules.EditRule;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * The student's Social Security Number must be exactly nine digits.
 *
 * <p>The pattern is compiled once as a static {@link Pattern} (rather than per
 * call via {@code String.matches}) to keep the hot path allocation-light under
 * load. We validate the strict 9-digit form that the API contract uses; a
 * missing SSN is treated as a required-field violation since this rule owns the
 * field. Normalising separators such as "123-45-6789" would be a small
 * extension if the contract ever accepts them.
 */
@Component
public class SsnFormatRule implements EditRule {

    private static final Pattern NINE_DIGITS = Pattern.compile("\\d{9}");

    @Override
    public String id() {
        return "SSN_FORMAT";
    }

    @Override
    public Severity severity() {
        return Severity.ERROR;
    }

    @Override
    public Optional<Violation> evaluate(FafsaApplication application) {
        String ssn = Optional.ofNullable(application.studentInfo())
                .map(StudentInfo::ssn)
                .orElse(null);

        if (ssn == null || ssn.isBlank()) {
            return Optional.of(new Violation(
                    id(),
                    severity(),
                    "Social Security Number is required."));
        }

        if (!NINE_DIGITS.matcher(ssn).matches()) {
            return Optional.of(new Violation(
                    id(),
                    severity(),
                    "Social Security Number must be exactly 9 digits."));
        }

        return Optional.empty();
    }
}
