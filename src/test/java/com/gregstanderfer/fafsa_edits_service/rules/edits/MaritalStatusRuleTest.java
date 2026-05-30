package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.model.SpouseInfo;
import com.gregstanderfer.fafsa_edits_service.model.StudentInfo;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link MaritalStatusRule}.
 */
class MaritalStatusRuleTest {

    private final MaritalStatusRule rule = new MaritalStatusRule();

    private FafsaApplication application(String maritalStatus, SpouseInfo spouse) {
        return new FafsaApplication(
                new StudentInfo("Jane", "Smith", "123456789", LocalDate.of(2000, 1, 1)),
                "independent", maritalStatus, spouse, null, null, "CA");
    }

    private static final SpouseInfo FULL_SPOUSE = new SpouseInfo("John", "Smith", "987654321");

    @Test
    void doesNotApplyWhenSingle() {
        assertThat(rule.evaluate(application("single", null))).isEmpty();
    }

    @Test
    void doesNotApplyWhenMaritalStatusMissing() {
        assertThat(rule.evaluate(application(null, null))).isEmpty();
    }

    @Test
    void passesWhenMarriedWithCompleteSpouse() {
        assertThat(rule.evaluate(application("married", FULL_SPOUSE))).isEmpty();
    }

    @Test
    void matchesMarriedCaseInsensitively() {
        assertThat(rule.evaluate(application("Married", FULL_SPOUSE))).isEmpty();
        assertThat(rule.evaluate(application("MARRIED", null))).isPresent();
    }

    @Test
    void failsWhenMarriedWithNoSpouseObject() {
        Optional<Violation> result = rule.evaluate(application("married", null));
        assertThat(result).isPresent();
        assertThat(result.get().ruleId()).isEqualTo("MARITAL_STATUS_SPOUSE");
        assertThat(result.get().severity()).isEqualTo(Severity.ERROR);
        assertThat(result.get().message()).contains("Spouse information is required");
    }

    @Test
    void failsWhenMarriedWithMissingSpouseName() {
        SpouseInfo noName = new SpouseInfo(null, null, "987654321");
        Optional<Violation> result = rule.evaluate(application("married", noName));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("Spouse name is required");
    }

    @Test
    void failsWhenMarriedWithMissingSpouseSsn() {
        SpouseInfo noSsn = new SpouseInfo("John", "Smith", "  ");
        Optional<Violation> result = rule.evaluate(application("married", noSsn));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("Spouse Social Security Number is required");
    }
}
