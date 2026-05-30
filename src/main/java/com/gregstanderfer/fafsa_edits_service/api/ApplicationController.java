package com.gregstanderfer.fafsa_edits_service.api;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import com.gregstanderfer.fafsa_edits_service.rules.RuleEngine;
import com.gregstanderfer.fafsa_edits_service.rules.ValidationResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Accepts FAFSA application data and returns the edit-rule validation result.
 * The controller is intentionally thin: it delegates all rule evaluation to
 * the {@link RuleEngine}.
 */
@RestController
@RequestMapping("/v1")
public class ApplicationController {

    private final RuleEngine ruleEngine;

    public ApplicationController(RuleEngine ruleEngine) {
        this.ruleEngine = ruleEngine;
    }

    @PostMapping("/application")
    public ValidationResult validate(@RequestBody FafsaApplication application) {
        return ruleEngine.evaluate(application);
    }
}
