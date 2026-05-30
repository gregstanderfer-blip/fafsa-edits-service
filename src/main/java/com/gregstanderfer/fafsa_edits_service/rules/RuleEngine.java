package com.gregstanderfer.fafsa_edits_service.rules;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Applies every configured {@link EditRule} to an application and aggregates
 * the results.
 *
 * <p>Spring injects all {@link EditRule} beans on the classpath, so adding a
 * new rule is just adding a new {@code @Component} &mdash; no wiring here
 * changes. The engine collects <em>all</em> violations (it never stops at the
 * first) so the caller sees everything that needs fixing in one pass.
 */
@Service
public class RuleEngine {

    private static final Comparator<Violation> BY_SEVERITY_THEN_ID =
            Comparator.comparing(Violation::severity).thenComparing(Violation::ruleId);

    private final List<EditRule> rules;

    public RuleEngine(List<EditRule> rules) {
        this.rules = rules;
    }

    public ValidationResult evaluate(FafsaApplication application) {
        List<Violation> violations = rules.stream()
                .map(rule -> rule.evaluate(application))
                .flatMap(Optional::stream)
                .sorted(BY_SEVERITY_THEN_ID)
                .toList();

        boolean success = violations.stream()
                .noneMatch(violation -> violation.severity() == Severity.ERROR);

        return new ValidationResult(success, violations);
    }
}
