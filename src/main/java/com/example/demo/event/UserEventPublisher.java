package com.example.demo.event;

import com.example.demo.model.User;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ============================================================================
 * EVENT PUBLISHER - Publishes custom application events
 * ============================================================================
 *
 * ApplicationEventPublisher is injected automatically by Spring.
 * Use it to publish custom events that listeners (consumers) can react to.
 *
 * KEY POINTS:
 * - Non-blocking: publish() returns immediately (sync by default, unless listener is @Async)
 * - Listeners are looked up in ApplicationContext by event type
 * - Multiple listeners can handle same event
 * - Listeners are called in registration order (unless @Async)
 *
 * ============================================================================
 */
@Component
public class UserEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(UserEventPublisher.class);
    private final ApplicationEventPublisher eventPublisher;

    public UserEventPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * Publish UserCreatedEvent to all registered listeners
     */
    public void publishUserCreated(User user) {
        log.debug("Publishing UserCreatedEvent for user: {}", user.getUsername());
        eventPublisher.publishEvent(new UserCreatedEvent(this, user));
        log.debug("UserCreatedEvent published (listeners notified)");
    }
}
