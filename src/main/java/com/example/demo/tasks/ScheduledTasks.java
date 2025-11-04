package com.example.demo.tasks;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Example scheduled task that logs heartbeat messages every minute.
 * Useful to demonstrate scheduling and background tasks.
 */
@Component
public class ScheduledTasks {
    private static final Logger log = LoggerFactory.getLogger(ScheduledTasks.class);

    @Scheduled(fixedRate = 60000)
    public void tick() {
        log.info("Scheduled tick at {}", Instant.now());
    }
}
