package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.model.StudentInfo;
import com.gregstanderfer.fafsa_edits_service.rules.EditRule;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;

/**
 * The student must be at least {@value #MINIMUM_AGE} years old as of today.
 *
 * <p>"Today" comes from an injected {@link Clock} so the boundary (exactly
 * {@value #MINIMUM_AGE} on their birthday) can be tested deterministically.
 * Date of birth is required: this rule owns that field, so a missing DOB is
 * itself a violation rather than a silent pass &mdash; the rule cannot be
 * evaluated without it.
 */
@Component
public class StudentAgeRule implements EditRule {

    static final int MINIMUM_AGE = 14;

    // Using clock so this can be easily passed in for testing purposes.
    private final Clock clock;

    public StudentAgeRule(Clock clock) {
        this.clock = clock;
    }

    @Override
    public String id() {
        return "STUDENT_AGE";
    }

    @Override
    public Severity severity() {
        return Severity.ERROR;
    }

    @Override
    public Optional<Violation> evaluate(FafsaApplication application) {
        LocalDate dateOfBirth = Optional.ofNullable(application.studentInfo())
                .map(StudentInfo::dateOfBirth)
                .orElse(null);
        if (dateOfBirth == null) {
            // Date of birth is required: this rule owns the field and cannot be
            // evaluated without it, so a missing DOB is itself a violation.
            return Optional.of(new Violation(
                    id(),
                    severity(),
                    "Date of birth is required."));
        }

        int age = Period.between(dateOfBirth, LocalDate.now(clock)).getYears();
        if (age < MINIMUM_AGE) {
            return Optional.of(new Violation(
                    id(),
                    severity(),
                    "Student must be at least " + MINIMUM_AGE + " years old."));
        }
        return Optional.empty();
    }
}
