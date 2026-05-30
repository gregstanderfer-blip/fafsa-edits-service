package com.gregstanderfer.fafsa_edits_service.api;

import com.gregstanderfer.fafsa_edits_service.model.FafsaApplication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Accepts FAFSA application data and returns the edit-rule validation result.
 *
 * <p>This first slice wires up the endpoint and payload contract only. Rule
 * evaluation is intentionally not implemented yet, so every well-formed request
 * currently returns a successful result with no violations.
 */
@RestController
@RequestMapping("/v1")
public class ApplicationController {

    @PostMapping("/application")
    public ValidationResult validate(@RequestBody FafsaApplication application) {
        // TODO: apply edit rules. For now, accept and echo a clean result.
        return ValidationResult.ok();
    }
}
