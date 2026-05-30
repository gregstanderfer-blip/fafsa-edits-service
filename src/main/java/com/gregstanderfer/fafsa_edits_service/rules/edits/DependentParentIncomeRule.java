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
 * When the student is a dependent, parent income is required.
 *
 * <p>Conditional rule: it applies only when dependency status is "dependent"
 * (matched case-insensitively, consistent with the other categorical fields)
 * and otherwise returns empty. This rule checks <em>presence</em> only &mdash;
 * a value of zero satisfies it. Whether the amount is negative is the separate
 * concern of the income-validation rule, so the two stay independent.
 */
@Component
public class DependentParentIncomeRule implements EditRule {

    private static final String DEPENDENT = "dependent";

    @Override
    public String id() {
        return "DEPENDENT_PARENT_INCOME";
    }

    @Override
    public Severity severity() {
        return Severity.ERROR;
    }

    @Override
    public Optional<Violation> evaluate(FafsaApplication application) {
        if (!isDependent(application.dependencyStatus())) {
            return Optional.empty();
        }

        BigDecimal parentIncome = Optional.ofNullable(application.income())
                .map(Income::parentIncome)
                .orElse(null);
        if (parentIncome == null) {
            return Optional.of(new Violation(
                    id(),
                    severity(),
                    "Parent income is required when dependency status is dependent."));
        }
        return Optional.empty();
    }

    private static boolean isDependent(String dependencyStatus) {
        return dependencyStatus != null && DEPENDENT.equalsIgnoreCase(dependencyStatus.trim());
    }
}
