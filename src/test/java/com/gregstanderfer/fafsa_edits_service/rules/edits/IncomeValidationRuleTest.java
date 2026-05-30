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
 * Unit tests for {@link IncomeValidationRule}.
 */
class IncomeValidationRuleTest {

    private final IncomeValidationRule rule = new IncomeValidationRule();

    private FafsaApplication application(Income income) {
        return application("dependent", income);
    }

    private FafsaApplication application(String dependencyStatus, Income income) {
        return new FafsaApplication(
                new StudentInfo("Jane", "Smith", "123456789", LocalDate.of(2000, 1, 1)),
                dependencyStatus, "single", null, null, income, "CA");
    }

    @Test
    void doesNotApplyWhenIncomeMissing() {
        assertThat(rule.evaluate(application(null))).isEmpty();
    }

    @Test
    void passesForPositiveIncome() {
        Income income = new Income(BigDecimal.valueOf(5000), BigDecimal.valueOf(65000));
        assertThat(rule.evaluate(application(income))).isEmpty();
    }

    @Test
    void passesForZeroIncome() {
        // Zero is valid; only strictly negative amounts fail.
        Income income = new Income(BigDecimal.ZERO, BigDecimal.ZERO);
        assertThat(rule.evaluate(application(income))).isEmpty();
    }

    @Test
    void failsForNegativeStudentIncome() {
        Income income = new Income(BigDecimal.valueOf(-1000), BigDecimal.valueOf(65000));
        Optional<Violation> result = rule.evaluate(application(income));
        assertThat(result).isPresent();
        assertThat(result.get().ruleId()).isEqualTo("INCOME_NON_NEGATIVE");
        assertThat(result.get().severity()).isEqualTo(Severity.ERROR);
        assertThat(result.get().message()).contains("Student income cannot be negative");
    }

    @Test
    void failsForNegativeParentIncome() {
        Income income = new Income(BigDecimal.valueOf(5000), BigDecimal.valueOf(-1));
        Optional<Violation> result = rule.evaluate(application(income));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("Parent income cannot be negative");
    }

    @Test
    void reportsStudentIncomeFirstWhenBothNegative() {
        Income income = new Income(BigDecimal.valueOf(-1), BigDecimal.valueOf(-1));
        Optional<Violation> result = rule.evaluate(application(income));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("Student income cannot be negative");
    }

    @Test
    void appliesToParentIncomeEvenWhenStudentIncomeMissing() {
        Income income = new Income(null, BigDecimal.valueOf(-500));
        Optional<Violation> result = rule.evaluate(application(income));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("Parent income cannot be negative");
    }

    @Test
    void ignoresNegativeParentIncomeWhenIndependent() {
        // Parent income is not part of an independent student's application.
        Income income = new Income(BigDecimal.valueOf(5000), BigDecimal.valueOf(-1));
        assertThat(rule.evaluate(application("independent", income))).isEmpty();
    }

    @Test
    void stillFailsNegativeStudentIncomeWhenIndependent() {
        Income income = new Income(BigDecimal.valueOf(-1), null);
        Optional<Violation> result = rule.evaluate(application("independent", income));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("Student income cannot be negative");
    }
}
