package com.example.demo.event;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ============================================================================
 * EVENT LISTENERS - React to application events
 * ============================================================================
 *
 * @EventListener - Spring detects return type is ApplicationEvent and auto-subscribes
 * @Async - Execute listener in separate thread (from TaskExecutor thread pool)
 *
 * LISTENER EXECUTION MODES:
 * - Synchronous (default): Listener runs in publisher's thread; blocks publisher until complete
 * - Asynchronous (@Async): Listener runs in separate thread; publisher continues immediately
 *
 * USE @Async for:
 * - Email sending (slow external API)
 * - Analytics logging (I/O bound)
 * - Search index updates (heavy processing)
 * - Webhook calls (network I/O)
 *
 * DON'T use @Async for:
 * - Cache updates (must be fast, synchronous)
 * - In-memory state changes (must complete before request returns)
 * - Data consistency critical operations
 *
 * ============================================================================
 * INTERVIEW QUESTIONS
 * ============================================================================
 *
 * Q1: What happens if @Async listener throws exception?
 * A: Exception is logged by AsyncExecutor; doesn't propagate to publisher.
 *    Make sure listeners have proper error handling.
 *
 * Q2: How many threads does @Async use?
 * A: Configured in spring.task.execution.pool.core-size and max-size in application.yml
 *    Default: core-size=2, max-size=8. If all threads busy, requests queue up.
 *
 * Q3: Can I control order of event listeners?
 * A: Use @Order annotation. Lower order = runs first.
 *    @Order(1) // Runs first
 *    @Order(2) // Runs second
 *    Only works for sync listeners; async listeners order is non-deterministic.
 *
 * Q4: How to get return value from async listener?
 * A: You can't directly. Async listeners return void or CompletableFuture.
 *    For results, use complementary events or query system state after event propagation.
 *
 * ============================================================================
 * PERFORMANCE IMPACT
 * ============================================================================
 *
 * Sync listeners: Block publisher; slower but guaranteed order and completion
 * Async listeners: Non-blocking; faster but need thread pool overhead + memory for threads
 *
 * Thread pool exhaustion: If @Async tasks queue up faster than they complete,
 * can cause thread pool saturation and application slowdown.
 * Monitor with: /actuator/metrics/executor.active
 *
 * ============================================================================
 */
@Component
public class UserEventListeners {
    private static final Logger log = LoggerFactory.getLogger(UserEventListeners.class);

    /**
     * Async listener: Send welcome email when user created
     * 
     * - Runs in separate thread (non-blocking)
     * - Simulates slow external API call (Thread.sleep)
     * - Any exception is logged by AsyncExecutor
     * 
     * PERFORMANCE: Doesn't block user creation request
     */
    @EventListener
    @Async
    public void onUserCreatedSendEmail(UserCreatedEvent event) {
        try {
            log.info("[ASYNC] Listener: Sending welcome email to {}", event.getUser().getUsername());
            
            // Simulate email service call (slow I/O)
            Thread.sleep(500);
            
            log.info("[ASYNC] Listener: Email sent to {}", event.getUser().getUsername());
        } catch (InterruptedException e) {
            log.error("[ASYNC] Listener: Email sending interrupted", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Sync listener: Log user creation event
     * 
     * - Runs in publisher's thread (blocking)
     * - Must be fast (no slow I/O)
     * - Logs immediately before returning to publisher
     * 
     * PERFORMANCE: Fast in-memory operation; suitable for sync
     */
    @EventListener
    public void onUserCreatedLog(UserCreatedEvent event) {
        log.info("[SYNC] Listener: User created - username: {}, fullName: {}", 
                event.getUser().getUsername(), event.getUser().getFullName());
    }

    /**
     * Another sync listener: Update cache or metrics
     * 
     * - Runs synchronously; should complete quickly
     * - Good for in-memory updates
     * 
     * Multiple listeners for same event are called sequentially
     */
    @EventListener
    public void onUserCreatedUpdateMetrics(UserCreatedEvent event) {
        log.debug("[SYNC] Listener: Updating metrics for new user");
        // Increment counter: metrics.counter("users.created").increment();
    }
}
