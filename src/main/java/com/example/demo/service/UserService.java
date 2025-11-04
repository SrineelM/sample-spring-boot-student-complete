package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repo.UserRepository;
import com.example.demo.event.UserEventPublisher;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for User-related operations.
 *
 * KEY INTERVIEW TOPICS COVERED:
 * - @Transactional for declarative transaction management (readOnly, timeout)
 * - @Cacheable for performance optimization (cache hits reduce DB queries)
 * - @CacheEvict for invalidating cache on data changes
 * - Application events for decoupling (UserEventPublisher)
 * - Resilience4j for fault tolerance (Circuit Breaker, Retry)
 *
 * PERFORMANCE CONSIDERATIONS:
 * - Cache hit rate: Monitor via /actuator/metrics/cache.gets{cache="usersCache"}
 * - Cache misses: Cache.misses metric; high rate means poor cache strategy
 * - Batch operations: See application.yml hibernate.jdbc.batch_size
 * - N+1 query prevention: Eager load associations when appropriate
 * - Transaction scope: Keep minimal (only DB operations, not business logic)
 */
@Service
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository repo;
    private final UserEventPublisher eventPublisher;

    /**
     * Constructor injection for dependencies
     * Both UserRepository and UserEventPublisher are required (not Optional)
     */
    public UserService(UserRepository repo, UserEventPublisher eventPublisher) {
        this.repo = repo;
        this.eventPublisher = eventPublisher;
    }

    /**
     * List all users with caching
     *
     * @Transactional(readOnly = true):
     *   - Marks TX as read-only (hint to DB; may optimize by avoiding write locks)
     *   - Timeout: If query exceeds this, throws TransactionTimedOutException
     *
     * @Cacheable(value = "usersCache"):
     *   - Cache key: Generated from method name + parameters
     *   - Cache miss: Method executed, result stored in cache
     *   - Cache hit: Cached value returned (DB not queried)
     *   - unless = "#result == null || #result.isEmpty()": Don't cache if empty list
     *
     * PERFORMANCE IMPACT:
     * - First call: Query DB + store result (~50ms)
     * - Subsequent calls: Return from cache (~1-5ms)
     * - Improvement: 10x-50x faster for cached results
     *
     * MONITORING:
     * - Cache hits/misses: /actuator/metrics/cache.gets
     * - Cache puts: /actuator/metrics/cache.puts
     */
    @Transactional(readOnly = true, timeout = 30)
    @Cacheable(value = "usersCache", unless = "#result == null || #result.isEmpty()")
    public List<User> listUsers() {
        log.debug("Fetching all users from DB (may be cached on subsequent calls)");
        List<User> users = repo.findAll();
        log.debug("Found {} users", users.size());
        return users;
    }

    /**
     * Create a new user with event publishing
     *
     * @Transactional:
     *   - Default propagation: REQUIRED (create TX if none, join if exists)
     *   - Default rollback: RuntimeException (checked exceptions don't rollback)
     *   - Wraps method in TX; on exception, automatically rolls back
     *
     * @CacheEvict(value = "usersCache", allEntries = true):
     *   - When new user created, invalidate entire cache (not just one entry)
     *   - If didn't evict: listUsers() would return stale data (missing new user)
     *   - Trade-off: Simpler logic but full cache clear (all entries gone)
     *   - Alternative: Partial evict by building better cache key
     *
     * EVENT PUBLISHING:
     *   - UserEventPublisher.publishUserCreated() sends event to listeners
     *   - Listeners: send email, log to analytics, update search index, etc.
     *   - Decoupling: User service doesn't know about listener side effects
     *   - Async listeners run in separate thread (@Async in listener)
     *
     * PERFORMANCE:
     * - Cache eviction: O(N) where N = cache size (usually < 1ms for small caches)
     * - Event publishing: Non-blocking (if listener async, returns immediately)
     * - If listener sync + slow: User creation waits for listener (avoid this!)
     */
    @Transactional
    @CacheEvict(value = "usersCache", allEntries = true)
    public User createUser(User u) {
        log.debug("Creating user: {}", u.getUsername());
        User saved = repo.save(u);
        
        // Publish event: listeners will handle side effects (email, metrics, etc.)
        eventPublisher.publishUserCreated(saved);
        
        log.debug("User created with ID: {}", saved.getId());
        return saved;
    }

    /**
     * Call external service with resilience patterns
     *
     * @Retry(name = "externalService"):
     *   - Configured in application.yml: max-attempts=3, wait-duration=500ms
     *   - On failure: Wait 500ms, retry up to 3 times
     *   - Retryable exceptions: ConnectException, IOException, SocketTimeoutException
     *   - When to use: Transient failures (network blips, temporary service downtime)
     *
     * @CircuitBreaker(name = "default"):
     *   - Configured in application.yml: failureRateThreshold=50, waitDuration=5s
     *   - Circuit states:
     *     - CLOSED: Normal operation, requests pass through
     *     - OPEN: Too many failures (50%+ fail rate); requests immediately fail with fallback
     *     - HALF_OPEN: After waitDuration (5s), try 3 test requests to recover
     *   - Benefit: Fail-fast for down services (don't waste time on retries)
     *   - fallbackMethod = "externalFallback": Called when circuit open
     *
     * EXAMPLE FLOW (simulated in code):
     * 1. If Math.random() < 0.6: Exception thrown (60% failure rate)
     * 2. CircuitBreaker detects high failure rate
     * 3. Opens circuit; subsequent calls immediately fail (don't hit service)
     * 4. After 5 seconds, tries HALF_OPEN (test 3 calls)
     * 5. If 3 test calls succeed, closes circuit (normal operation resumes)
     *
     * INTERVIEW QUESTION:
     * Q: Why is CircuitBreaker better than just retrying?
     * A: Retry keeps hammering down service; adds load, delays recovery
     *    CircuitBreaker fails-fast when service down; lets it recover without load
     *    Prevents cascading failures (if Service A calls down Service B, A doesn't degrade)
     */
    @Retry(name = "externalService")
    @CircuitBreaker(name = "default", fallbackMethod = "externalFallback")
    public String callExternalService() throws InterruptedException {
        log.debug("Calling external service...");
        
        // Simulate random failures (60% chance)
        if (Math.random() < 0.6) {
            throw new RuntimeException("External service failed (simulated)");
        }
        
        // Simulate slow response (100ms)
        Thread.sleep(100);
        
        log.debug("External service responded OK");
        return "OK";
    }

    /**
     * Fallback method called when CircuitBreaker open
     * Must match @CircuitBreaker method signature (except return type can be wrapped)
     * 
     * This prevents cascade failures:
     * - Service down → CircuitBreaker opens → fallback returns "FALLBACK: ..."
     * - Caller gets response immediately (not waiting for timeout)
     * - Caller can decide: use cache, use default, etc.
     */
    public String externalFallback(Throwable ex) {
        log.warn("External service fallback: {}", ex.getMessage());
        return "FALLBACK: " + ex.getMessage();
    }
}
