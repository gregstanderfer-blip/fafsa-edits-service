package com.gregstanderfer.fafsa_edits_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Exposes the system {@link Clock} as a bean so that any rule needing "today"
 * (e.g. age calculations) depends on an injected clock rather than reading the
 * wall clock directly. Tests can supply a fixed clock to pin "now" and assert
 * exact date boundaries deterministically.
 * 
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}
