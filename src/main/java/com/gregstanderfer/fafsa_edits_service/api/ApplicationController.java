package com.gregstanderfer.fafsa_edits_service.api;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.rules.RuleEngine;
import com.gregstanderfer.fafsa_edits_service.rules.ValidationResult;
import com.gregstanderfer.fafsa_edits_service.rules.Violation;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Collectors;

/**
 * Accepts FAFSA application data and returns the edit-rule validation result.
 * The controller is intentionally thin: it delegates all rule evaluation to
 * the {@link RuleEngine} and adds operational concerns (logging and metrics).
 *
 * <p>Note on privacy: the application payload contains PII (SSN, date of birth,
 * names) and is deliberately never logged. Only non-sensitive outcomes &mdash;
 * counts and rule ids &mdash; are recorded.
 */
@RestController
@RequestMapping("/v1")
public class ApplicationController {

    private static final Logger log = LoggerFactory.getLogger(ApplicationController.class);

    private final RuleEngine ruleEngine;
    private final MeterRegistry meterRegistry;

    public ApplicationController(RuleEngine ruleEngine, MeterRegistry meterRegistry) {
        this.ruleEngine = ruleEngine;
        this.meterRegistry = meterRegistry;
    }

    @PostMapping("/application")
    public ValidationResult validate(@RequestBody FafsaApplication application) {
        log.info("Received application validation request");

        Timer.Sample sample = Timer.start(meterRegistry);
        ValidationResult result = ruleEngine.evaluate(application);
        sample.stop(meterRegistry.timer("fafsa.validation.duration"));

        recordMetrics(result);
        logOutcome(result);
        return result;
    }

    /** Count applications by outcome and tally each violation by rule id. */
    private void recordMetrics(ValidationResult result) {
        meterRegistry.counter("fafsa.applications.validated",
                "outcome", result.success() ? "valid" : "invalid").increment();
        for (Violation violation : result.violations()) {
            meterRegistry.counter("fafsa.rule.violations", "rule", violation.ruleId()).increment();
        }
    }

    private void logOutcome(ValidationResult result) {
        if (result.success()) {
            log.info("Application valid: no violations");
        } else {
            String ruleIds = result.violations().stream()
                    .map(Violation::ruleId)
                    .collect(Collectors.joining(", "));
            log.info("Application invalid: {} violation(s) [{}]",
                    result.violations().size(), ruleIds);
        }
    }
}
