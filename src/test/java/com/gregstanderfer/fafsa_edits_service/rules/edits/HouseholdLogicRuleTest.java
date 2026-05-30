package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.model.Household;
import com.gregstanderfer.fafsa_edits_service.model.StudentInfo;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link HouseholdLogicRule}, which owns both the presence of
 * the household counts and their relationship.
 */
class HouseholdLogicRuleTest {

    private final HouseholdLogicRule rule = new HouseholdLogicRule();

    private FafsaApplication application(Household household) {
        return new FafsaApplication(
                new StudentInfo("Jane", "Smith", "123456789", LocalDate.of(2000, 1, 1)),
                "independent", "single", null, household, null, "CA");
    }

    @Test
    void passesWhenCollegeFewerThanHousehold() {
        assertThat(rule.evaluate(application(new Household(4, 1)))).isEmpty();
    }

    @Test
    void passesWhenCollegeEqualsHousehold() {
        // Boundary: everyone in the household is in college.
        assertThat(rule.evaluate(application(new Household(3, 3)))).isEmpty();
    }

    @Test
    void passesWhenCountsAreZero() {
        // Presence-only: zero is a provided value and satisfies the required check.
        assertThat(rule.evaluate(application(new Household(0, 0)))).isEmpty();
    }

    @Test
    void failsWhenCollegeExceedsHousehold() {
        Optional<Violation> result = rule.evaluate(application(new Household(2, 5)));
        assertThat(result).isPresent();
        assertThat(result.get().ruleId()).isEqualTo("HOUSEHOLD");
        assertThat(result.get().severity()).isEqualTo(Severity.ERROR);
        assertThat(result.get().message()).contains("cannot exceed");
    }

    @Test
    void failsWhenHouseholdMissingEntirely() {
        Optional<Violation> result = rule.evaluate(application(null));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("Number in household is required");
    }

    @Test
    void failsWhenNumberInHouseholdMissing() {
        Optional<Violation> result = rule.evaluate(application(new Household(null, 2)));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("Number in household is required");
    }

    @Test
    void failsWhenNumberInCollegeMissing() {
        Optional<Violation> result = rule.evaluate(application(new Household(4, null)));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("Number in college is required");
    }
}
