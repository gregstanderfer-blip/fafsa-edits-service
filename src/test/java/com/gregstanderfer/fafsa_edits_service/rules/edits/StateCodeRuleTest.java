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
 * Unit tests for {@link StateCodeRule}.
 */
class StateCodeRuleTest {

    private final StateCodeRule rule = new StateCodeRule();

    private FafsaApplication applicationWithState(String state) {
        return new FafsaApplication(
                new StudentInfo("Jane", "Smith", "123456789", LocalDate.of(2000, 1, 1)),
                "independent", "single", null, null, null, state);
    }

    @Test
    void passesForValidState() {
        assertThat(rule.evaluate(applicationWithState("CA"))).isEmpty();
    }

    @Test
    void passesForTerritory() {
        assertThat(rule.evaluate(applicationWithState("PR"))).isEmpty();
    }

    @Test
    void passesForMilitaryCode() {
        assertThat(rule.evaluate(applicationWithState("AE"))).isEmpty();
    }

    @Test
    void normalizesLowercaseInput() {
        assertThat(rule.evaluate(applicationWithState("ca"))).isEmpty();
    }

    @Test
    void normalizesSurroundingWhitespace() {
        assertThat(rule.evaluate(applicationWithState("  ny  "))).isEmpty();
    }

    @Test
    void failsForUnknownCode() {
        Optional<Violation> result = rule.evaluate(applicationWithState("XX"));
        assertThat(result).isPresent();
        assertThat(result.get().ruleId()).isEqualTo("STATE_CODE");
        assertThat(result.get().severity()).isEqualTo(Severity.ERROR);
        assertThat(result.get().message()).contains("valid");
    }

    @Test
    void flagsMissingStateAsRequired() {
        Optional<Violation> result = rule.evaluate(applicationWithState(null));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("required");
    }

    @Test
    void flagsBlankStateAsRequired() {
        Optional<Violation> result = rule.evaluate(applicationWithState("   "));
        assertThat(result).isPresent();
        assertThat(result.get().message()).contains("required");
    }
}
