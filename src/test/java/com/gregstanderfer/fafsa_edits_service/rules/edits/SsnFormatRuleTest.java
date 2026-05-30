package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.model.StudentInfo;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link SsnFormatRule}.
 */
class SsnFormatRuleTest {

    private final SsnFormatRule rule = new SsnFormatRule();

    private FafsaApplication applicationWithSsn(String ssn) {
        return new FafsaApplication(
                new StudentInfo("Jane", "Smith", ssn, LocalDate.of(2000, 1, 1)),
                "dependent", "single", null, null, null, "CA");
    }

    @Test
    void passesForExactlyNineDigits() {
        assertThat(rule.evaluate(applicationWithSsn("123456789"))).isEmpty();
    }

    @Test
    void failsForNonNumericValue() {
        Optional<Violation> result = rule.evaluate(applicationWithSsn("invalid"));
        assertThat(result).isPresent();
        assertThat(result.get().ruleId()).isEqualTo("SSN_FORMAT");
        assertThat(result.get().severity()).isEqualTo(Severity.ERROR);
        assertThat(result.get().message()).contains("9 digits");
    }

    @Test
    void failsForTooFewDigits() {
        assertThat(rule.evaluate(applicationWithSsn("12345"))).isPresent();
    }

    @Test
    void failsForTooManyDigits() {
        assertThat(rule.evaluate(applicationWithSsn("1234567890"))).isPresent();
    }

    @Test
    void passesForDashSeparatedSsn() {
        // Separators are normalised away before validation, consistent with how
        // marital status ignores case.
        assertThat(rule.evaluate(applicationWithSsn("123-45-6789"))).isEmpty();
    }

    @Test
    void passesForSpaceSeparatedSsn() {
        assertThat(rule.evaluate(applicationWithSsn("123 45 6789"))).isEmpty();
    }

    @Test
    void failsForLettersEvenAfterNormalisation() {
        // Only spaces/hyphens are stripped, so non-numeric content still fails.
        assertThat(rule.evaluate(applicationWithSsn("12-34-five"))).isPresent();
    }

    @Test
    void flagsMissingSsnAsRequired() {
        Optional<Violation> result = rule.evaluate(applicationWithSsn(null));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("required");
    }

    @Test
    void flagsBlankSsnAsRequired() {
        Optional<Violation> result = rule.evaluate(applicationWithSsn("   "));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("required");
    }
}
