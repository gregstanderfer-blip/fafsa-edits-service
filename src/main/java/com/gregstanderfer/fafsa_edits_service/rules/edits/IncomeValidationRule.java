package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.model.Income;
import com.gregstanderfer.fafsa_edits_service.rules.EditRule;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Income amounts cannot be negative.
 *
 * <p>Applies to both student and parent income. Only present values are
 * checked &mdash; absence is the concern of the presence rules, not this one.
 * Zero is valid; only strictly negative amounts fail. The fields are checked in
 * order and the first negative value is reported with a field-specific message,
 * honoring the one-violation-per-rule contract.
 */
@Component
public class IncomeValidationRule implements EditRule {

    @Override
    public String id() {
        return "INCOME_NON_NEGATIVE";
    }

    @Override
    public Severity severity() {
        return Severity.ERROR;
    }

    @Override
    public Optional<Violation> evaluate(FafsaApplication application) {
        Income income = application.income();
        if (income == null) {
            return Optional.empty();
        }

        if (isNegative(income.studentIncome())) {
            return violation("Student income cannot be negative.");
        }
        // Parent income is only relevant for dependent students; for an
        // independent student it is not part of the application and is ignored.
        if (application.isDependent() && isNegative(income.parentIncome())) {
            return violation("Parent income cannot be negative.");
        }
        return Optional.empty();
    }

    private static boolean isNegative(BigDecimal value) {
        // So this gave me a huge debate and I would need to talk to the owners.  I can imagine income to be
        // missing from students if they are dependent or not.  I would like to enforce 0, but I think that
        // could be a confusing thing for students who have never worked.  We are also validating parent income
        // elsewhere.
        return value != null && value.compareTo(BigDecimal.ZERO) < 0;
    }

    private Optional<Violation> violation(String message) {
        return Optional.of(new Violation(id(), severity(), message));
    }
}
