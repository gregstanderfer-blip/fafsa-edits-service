package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.model.StudentInfo;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link StudentAgeRule}. A fixed clock pins "today" to
 * 2026-05-29 so the age boundary can be asserted exactly.
 */
class StudentAgeRuleTest {

    private static final Clock FIXED_CLOCK =
            Clock.fixed(Instant.parse("2026-05-29T00:00:00Z"), ZoneOffset.UTC);

    private final StudentAgeRule rule = new StudentAgeRule(FIXED_CLOCK);

    private FafsaApplication applicationWithDob(LocalDate dateOfBirth) {
        return new FafsaApplication(
                new StudentInfo("Jane", "Smith", "123456789", dateOfBirth),
                "dependent", "single", null, null, null, "CA");
    }

    @Test
    void passesWhenStudentIsWellOverMinimumAge() {
        Optional<Violation> result = rule.evaluate(applicationWithDob(LocalDate.of(2000, 1, 1)));
        assertThat(result).isEmpty();
    }

    @Test
    void passesOnExactly14thBirthday() {
        // Turns 14 exactly on the fixed "today".
        Optional<Violation> result = rule.evaluate(applicationWithDob(LocalDate.of(2012, 5, 29)));
        assertThat(result).isEmpty();
    }

    @Test
    void failsOneDayBefore14thBirthday() {
        // Turns 14 tomorrow -> still 13 today.
        Optional<Violation> result = rule.evaluate(applicationWithDob(LocalDate.of(2012, 5, 30)));
        assertThat(result).isPresent();
        assertThat(result.get().ruleId()).isEqualTo("STUDENT_AGE");
        assertThat(result.get().severity()).isEqualTo(Severity.ERROR);
    }

    @Test
    void flagsMissingDateOfBirthAsRequired() {
        Optional<Violation> result = rule.evaluate(applicationWithDob(null));
        assertThat(result).isPresent();
        assertThat(result.get().ruleId()).isEqualTo("STUDENT_AGE");
        assertThat(result.get().severity()).isEqualTo(Severity.ERROR);
        assertThat(result.get().message()).contains("required");
    }
}
