package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.model.Household;
import com.gregstanderfer.fafsa_edits_service.rules.EditRule;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Validates household composition.
 *
 * <p>This rule owns the household field. Both counts are required &mdash;
 * household size is essential to the aid calculation, so a missing count is an
 * incomplete application. When both are present, the number in college cannot
 * exceed the number in the household (equal is valid: everyone in the household
 * is in college). A value of zero is present and so satisfies the required
 * check. Checks run in order and the first problem is reported, honoring the
 * one-violation-per-rule contract.
 */
@Component
public class HouseholdLogicRule implements EditRule {

    @Override
    public String id() {
        return "HOUSEHOLD";
    }

    @Override
    public Severity severity() {
        return Severity.ERROR;
    }

    @Override
    public Optional<Violation> evaluate(FafsaApplication application) {
        Household household = application.household();
        Integer numberInHousehold = household == null ? null : household.numberInHousehold();
        Integer numberInCollege = household == null ? null : household.numberInCollege();

        // This I also had a huge debate on.  There needs to be 1 person in the household.  That is nonsensical,
        // but I looked up FAFSA applications and traditionally you put YOURSELF (the person applying for aid),
        // as someone going to college for that year, so you are "in college".  This means it must be required.
        if (numberInHousehold == null) {
            return violation("Number in household is required.");
        }
        if (numberInCollege == null) {
            return violation("Number in college is required.");
        }
        if (numberInCollege > numberInHousehold) {
            return violation("Number in college cannot exceed number in household.");
        }
        return Optional.empty();
    }

    private Optional<Violation> violation(String message) {
        return Optional.of(new Violation(id(), severity(), message));
    }
}
