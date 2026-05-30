package com.gregstanderfer.fafsa_edits_service.rules.edits;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.model.SpouseInfo;
import com.gregstanderfer.fafsa_edits_service.rules.EditRule;
import com.gregstanderfer.fafsa_edits_service.rules.Severity;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * When the student is married, spouse information (name and SSN) is required.
 *
 * <p>This is a conditional rule: it only applies when marital status is
 * "married" (matched case-insensitively). For anyone else it does not apply and
 * returns empty.
 *
 * <p>Because a rule reports at most one violation, the required spouse fields
 * are checked in priority order (presence of the object, then name, then SSN)
 * and the first missing piece is reported. We validate spouse field
 * <em>presence</em> here; spouse SSN <em>format</em> is intentionally not
 * re-validated to avoid duplicating {@link SsnFormatRule}'s logic. If that
 * became necessary, the 9-digit check would be extracted into a shared helper
 * used by both rules.
 */
@Component
public class MaritalStatusRule implements EditRule {

    private static final String MARRIED = "married";

    @Override
    public String id() {
        return "MARITAL_STATUS_SPOUSE";
    }

    @Override
    public Severity severity() {
        return Severity.ERROR;
    }

    @Override
    public Optional<Violation> evaluate(FafsaApplication application) {
        if (!isMarried(application.maritalStatus())) {
            return Optional.empty();
        }

        SpouseInfo spouse = application.spouseInfo();
        if (spouse == null) {
            return violation("Spouse information is required when marital status is married.");
        }
        if (isBlank(spouse.firstName()) || isBlank(spouse.lastName())) {
            return violation("Spouse name is required when marital status is married.");
        }
        if (isBlank(spouse.ssn())) {
            return violation("Spouse Social Security Number is required when marital status is married.");
        }
        return Optional.empty();
    }

    private static boolean isMarried(String maritalStatus) {
        return maritalStatus != null && MARRIED.equalsIgnoreCase(maritalStatus.trim());
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private Optional<Violation> violation(String message) {
        return Optional.of(new Violation(id(), severity(), message));
    }
}
