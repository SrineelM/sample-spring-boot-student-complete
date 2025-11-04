package com.example.demo.event;

import com.example.demo.model.User;
import org.springframework.context.ApplicationEvent;

/**
 * ============================================================================
 * CUSTOM APPLICATION EVENT - Event-Driven Architecture
 * ============================================================================
 *
 * Part of Spring's event-driven architecture using the Observer pattern.
 * ApplicationEvent is published by ApplicationEventPublisher and consumed by @EventListener beans.
 *
 * USE CASES:
 * - Send welcome email when user created
 * - Log user creation to analytics system
 * - Trigger cache invalidation
 * - Update search index
 * - Send notifications to related services
 * - Audit trail logging
 *
 * ADVANTAGES:
 * - Decoupling: User creation logic doesn't know about side effects
 * - Asynchronous processing: Listeners run in separate threads (@Async)
 * - Scalability: Add new listeners without changing existing code
 * - Testability: Mock listeners independently
 *
 * ============================================================================
 * INTERVIEW QUESTIONS
 * ============================================================================
 *
 * Q1: Event-driven vs Request-response?
 * A: Request-response: Caller waits for response (synchronous, tight coupling)
 *    Event-driven: Caller publishes event, continues (asynchronous, loose coupling)
 *
 * Q2: When should events be async (@Async) vs sync?
 * A: Async: Email sending, external API calls, heavy processing (doesn't block main request)
 *    Sync: Cache updates, in-memory state changes (must complete before continuing)
 *
 * Q3: How to handle event listener failures?
 * A: By default, exception in listener propagates to publisher.
 *    Use try-catch in listener to handle gracefully, or configure error handler.
 *
 * ============================================================================
 */
public class UserCreatedEvent extends ApplicationEvent {
    private final User user;

    /**
     * @param source The object that triggered this event (typically 'this' from publisher)
     * @param user The newly created user
     */
    public UserCreatedEvent(Object source, User user) {
        super(source);
        this.user = user;
    }

    public User getUser() {
        return user;
    }
}
