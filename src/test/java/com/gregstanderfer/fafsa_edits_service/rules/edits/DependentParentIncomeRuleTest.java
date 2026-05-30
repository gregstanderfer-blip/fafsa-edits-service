package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.model.Income;
import com.gregstanderfer.fafsa_edits_service.model.StudentInfo;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for {@link DependentParentIncomeRule}.
 */
class DependentParentIncomeRuleTest {

    private final DependentParentIncomeRule rule = new DependentParentIncomeRule();

    private FafsaApplication application(String dependencyStatus, Income income) {
        return new FafsaApplication(
                new StudentInfo("Jane", "Smith", "123456789", LocalDate.of(2000, 1, 1)),
                dependencyStatus, "single", null, null, income, "CA");
    }

    @Test
    void doesNotApplyWhenIndependent() {
        assertThat(rule.evaluate(application("independent", null))).isEmpty();
    }

    @Test
    void doesNotApplyWhenDependencyStatusMissing() {
        assertThat(rule.evaluate(application(null, null))).isEmpty();
    }

    @Test
    void passesWhenDependentWithParentIncome() {
        Income income = new Income(BigDecimal.valueOf(5000), BigDecimal.valueOf(65000));
        assertThat(rule.evaluate(application("dependent", income))).isEmpty();
    }

    @Test
    void passesWhenDependentWithZeroParentIncome() {
        // Presence-only: zero is a provided value and satisfies this rule.
        Income income = new Income(BigDecimal.valueOf(5000), BigDecimal.ZERO);
        assertThat(rule.evaluate(application("dependent", income))).isEmpty();
    }

    @Test
    void matchesDependentCaseInsensitively() {
        Income income = new Income(BigDecimal.valueOf(5000), BigDecimal.valueOf(65000));
        assertThat(rule.evaluate(application("Dependent", income))).isEmpty();
        assertThat(rule.evaluate(application("DEPENDENT", null))).isPresent();
    }

    @Test
    void failsWhenDependentWithNoIncomeObject() {
        Optional<Violation> result = rule.evaluate(application("dependent", null));
        assertThat(result).isPresent();
        assertThat(result.get().ruleId()).isEqualTo("DEPENDENT_PARENT_INCOME");
        assertThat(result.get().severity()).isEqualTo(Severity.ERROR);
        assertThat(result.get().message()).contains("Parent income is required");
    }

    @Test
    void failsWhenDependentWithStudentIncomeButNoParentIncome() {
        Income income = new Income(BigDecimal.valueOf(5000), null);
        Optional<Violation> result = rule.evaluate(application("dependent", income));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("Parent income is required");
    }
}
