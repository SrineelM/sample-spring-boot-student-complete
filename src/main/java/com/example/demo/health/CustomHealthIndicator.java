package com.example.demo.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * Custom health indicator to demonstrate adding application-specific checks.
 * This will appear under 'custom' in /actuator/health output.
 */
@Component("custom")
public class CustomHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        // Add real checks here. For demo return UP with additional details.
        return Health.up()
                .withDetail("description", "Custom application-specific health check")
                .withDetail("timestamp", System.currentTimeMillis())
                .build();
    }
}
