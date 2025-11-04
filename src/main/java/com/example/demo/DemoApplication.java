package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.ApplicationRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ============================================================================
 * MAIN APPLICATION ENTRY POINT
 * ============================================================================
 *
 * Annotations demonstrate core Spring Boot capabilities:
 *
 * @SpringBootApplication: Combines @Configuration, @EnableAutoConfiguration, @ComponentScan
 *   - Enables auto-configuration based on classpath (e.g., WebMvcAutoConfiguration if spring-web present)
 *   - Scans for @Component, @Service, @Repository, @Controller beans
 *
 * @EnableCaching: Activates Spring's annotation-driven cache management
 *   - Enables @Cacheable, @CacheEvict, @CachePut decorators
 *   - CacheManager bean required (auto-configured from spring.cache.type)
 *   - Use cases: Reduce DB queries, cache computed values, improve performance
 *
 * @EnableScheduling: Enables @Scheduled method execution
 *   - Discovers @Scheduled methods and runs them on schedule
 *   - Thread pool size configured via spring.task.scheduling.pool.size
 *   - Use cases: Cleanup tasks, periodic health checks, data sync
 *
 * @EnableMethodSecurity: Enables method-level security annotations
 *   - prePostEnabled = true: @PreAuthorize, @PostAuthorize
 *   - securedEnabled = true: @Secured
 *   - jsr250Enabled = true: @RolesAllowed, @DenyAll, @PermitAll
 *   - Use for: Fine-grained access control (role-based or permission-based)
 *
 * ============================================================================
 * BEAN LIFECYCLE & SPRING BOOT STARTUP
 * ============================================================================
 *
 * Spring Boot startup phases (optimized for fast startup):
 * 1. Create SpringApplication with @SpringBootApplication config
 * 2. Load properties from application.yml, environment variables, system properties
 * 3. Create ApplicationContext using AnnotationConfigServletWebServerApplicationContext
 * 4. Perform auto-configuration (scan classpath for @Configuration classes)
 * 5. Register all @Component, @Service, @Repository, @Controller beans
 * 6. For each bean: constructor → dependency injection → @PostConstruct
 * 7. Fire all *Aware callbacks (BeanNameAware, ApplicationContextAware, etc.)
 * 8. Instantiate EmbeddedTomcat and bind to configured port
 * 9. Print startup message with startup time
 * 10. Execute ApplicationRunner and CommandLineRunner beans
 *
 * ============================================================================
 * FAST STARTUP OPTIMIZATION TECHNIQUES
 * ============================================================================
 *
 * 1. Lazy initialization: @Lazy annotation defers bean creation until first use
 *    (Trade-off: first request slower, but startup faster)
 *
 * 2. Exclude auto-configurations: @SpringBootApplication(exclude = {...})
 *    Prevents loading unnecessary auto-configs (e.g., DataSourceAutoConfiguration)
 *
 * 3. Use virtual threads (Java 19+): -XX:+UseVirtualThreads
 *    Lighter-weight threads enable more concurrent operations with less memory
 *
 * 4. Minimize classpath scanning: Smaller classpath = faster @ComponentScan
 *
 * 5. JVM flags for faster startup:
 *    -XX:TieredStopAtLevel=1: Disable profiling tier compilation (faster startup)
 *    -XX:+UseStringDeduplication: Reduce string object memory (faster GC)
 *    -Xverify:none: Disable bytecode verification (risky, usually not worth it)
 *    -XX:+FastStringEncoding: Optimize string encoding
 *
 * 6. AOT (Ahead-of-Time) compilation: Spring Native GraalVM
 *    Pre-compiles Spring to native machine code (~100ms startup)
 *    Trade-off: Reflection limitations, complex build, larger binary
 *
 * 7. CRaC (Coordinated Restore at Checkpoint): Java 19+ experimental
 *    Snapshot JVM state after warmup; restore instead of restart
 *    Use case: Container orchestration rapid restarts
 *
 * ============================================================================
 * JVM MEMORY & GC CONSIDERATIONS
 * ============================================================================
 *
 * Heap sizing:
 * - -Xms512m -Xmx1024m: Set both equal to prevent resizing pauses
 * - Size: 25-50% of system memory (leave room for OS, off-heap)
 * - Too small: GC thrashing, OutOfMemoryError
 * - Too large: Long GC pauses, unresponsive app
 *
 * Garbage collection:
 * - G1GC: Recommended for heaps > 4GB (low latency, predictable pauses)
 * - Serial GC: Single-threaded (suitable for small heaps, low CPU)
 * - Parallel GC: Multi-threaded (good for large heaps, high throughput)
 *
 * GC flags:
 * - -XX:+UseG1GC: Use G1GC algorithm
 * - -XX:MaxGCPauseMillis=200: Target 200ms pause time
 * - -XX:+PrintGCDetails: Log GC events (useful for tuning)
 * - -XX:+UseStringDeduplication: Dedup strings (memory optimization)
 *
 * Monitor heap: jstat -gc <pid> 1000 (print every 1 second)
 *
 * ============================================================================
 * INTERVIEW QUESTIONS
 * ============================================================================
 *
 * Q1: What's the difference between @ComponentScan and @EnableAutoConfiguration?
 * A: @ComponentScan finds beans in your code (@Component, @Service, etc.)
 *    @EnableAutoConfiguration auto-configures beans based on classpath (Spring Boot magic)
 *    Both are in @SpringBootApplication
 *
 * Q2: How long should Spring Boot startup take?
 *    A: Dev: 1-3 seconds typical
 *       Production: 2-10 seconds depending on app complexity
 *       Slow startup (> 30s) indicates heavy initialization or large classpath
 *
 * Q3: What's the purpose of ApplicationRunner?
 * A: Runs after Spring context fully initialized
 *    Use for: DB migrations, cache warming, health checks, initialization logging
 *
 * Q4: Can I prevent Spring from creating certain beans?
 * A: Yes: @Conditional, @ConditionalOnProperty, @ConditionalOnClass
 *    Or exclude auto-config: @SpringBootApplication(exclude = {...})
 *
 * Q5: How does @Lazy annotation help with startup time?
 * A: Defers bean creation until first use (@Autowired injection still works via proxy)
 *    Trade-off: First request to that bean is slower, but startup faster
 *
 * ============================================================================
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
@EnableMethodSecurity(
    prePostEnabled = true,
    securedEnabled = true,
    jsr250Enabled = true
)
public class DemoApplication {
    private static final Logger log = LoggerFactory.getLogger(DemoApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    /**
     * ApplicationRunner bean executes after Spring context fully initialized
     * All beans are created, @PostConstruct methods called, app ready for requests
     *
     * Use cases:
     * - Database migrations (Flyway, Liquibase)
     * - Cache warming (pre-load frequently accessed data)
     * - External service health checks
     * - Initialize background threads/schedulers
     * - Print startup information for debugging
     *
     * If ApplicationRunner throws exception, startup fails (app exits)
     */
    @Bean
    public ApplicationRunner appRunner() {
        return args -> {
            log.info("============================================================");
            log.info("Spring Boot Application Started Successfully!");
            log.info("============================================================");
            log.info("Application Name: demo-student-complete v2.0.0");
            log.info("Java Version: {}", System.getProperty("java.version"));
            log.info("Available Processors: {}", Runtime.getRuntime().availableProcessors());
            log.info("Max Memory: {} MB", Runtime.getRuntime().maxMemory() / (1024 * 1024));
            log.info("Spring Profiles Active: {}", String.join(", ", args.getOptionValues("spring.profiles.active")));
            log.info("============================================================");
            log.info("");
            log.info("📚 LEARNING TOPICS COVERED:");
            log.info("  ✓ Bean Lifecycle (@PostConstruct, @PreDestroy, InitializingBean)");
            log.info("  ✓ Transaction Management (Declarative & Programmatic, Propagation)");
            log.info("  ✓ Application Events (Event-driven architecture, @EventListener, @Async)");
            log.info("  ✓ AOP (Aspect-Oriented Programming, @Around, ProceedingJoinPoint)");
            log.info("  ✓ WebSocket (Real-time bidirectional communication, STOMP)");
            log.info("  ✓ Reactive Programming (Project Reactor, Mono, Flux, backpressure)");
            log.info("  ✓ Security (JWT tokens, @PreAuthorize, method-level security)");
            log.info("  ✓ Caching (Caffeine, @Cacheable, @CacheEvict)");
            log.info("  ✓ Resilience (Circuit Breaker, Retry, Bulkhead via Resilience4j)");
            log.info("  ✓ Performance Tuning (Connection pooling, Thread pools, GC)");
            log.info("  ✓ Concurrency (CompletableFuture, @Async, thread scheduling)");
            log.info("  ✓ Docker & Kubernetes (Multi-stage builds, Probes, HPA)");
            log.info("  ✓ Monitoring (Actuator, Metrics, Prometheus)");
            log.info("");
            log.info("🌐 KEY ENDPOINTS:");
            log.info("  GET  /api/users                    - List users (cached)");
            log.info("  POST /api/users                    - Create user (triggers event)");
            log.info("  POST /auth/login                   - Login for JWT token");
            log.info("  GET  /api/users/secure/hello       - Protected endpoint");
            log.info("  GET  /reactive/stream              - Server-Sent Events");
            log.info("  WS   /ws-chat                      - WebSocket chat");
            log.info("  GET  /actuator/health              - Health check");
            log.info("  GET  /actuator/metrics/prometheus  - Metrics for monitoring");
            log.info("");
            log.info("🔐 DEFAULT CREDENTIALS:");
            log.info("  Username: student       Password: password       Role: ROLE_USER");
            log.info("  Username: admin         Password: adminpass      Role: ROLE_ADMIN");
            log.info("");
            log.info("🚀 PERFORMANCE OPTIMIZATIONS ENABLED:");
            log.info("  ✓ G1GC garbage collection (low-latency, predictable pauses)");
            log.info("  ✓ Connection pool tuning (HikariCP, max-pool-size=20)");
            log.info("  ✓ Hibernate batch operations (batch_size=20)");
            log.info("  ✓ In-memory caching (Caffeine, 1000 entries, 10m TTL)");
            log.info("  ✓ Async task execution (core=5, max=10 threads)");
            log.info("  ✓ Circuit breaker & retry patterns (Resilience4j)");
            log.info("");
            log.info("📖 QUICK START:");
            log.info("  1. Visit http://localhost:8080");
            log.info("  2. Try endpoints: curl http://localhost:8080/api/users");
            log.info("  3. Login: curl -X POST http://localhost:8080/auth/login -d 'username=student&password=password'");
            log.info("  4. Read comments in source code for detailed explanations");
            log.info("");
            log.info("💡 FOR INTERVIEW PREPARATION:");
            log.info("  - Review TransactionManagementDemo.java for TX patterns");
            log.info("  - Study PerformanceMonitoringAspect.java for AOP");
            log.info("  - Check UserEventListeners.java for event-driven architecture");
            log.info("  - See BeanLifecycleDemo.java for bean lifecycle");
            log.info("  - Read k8s-deployment.yaml for production deployment patterns");
            log.info("");
            log.info("============================================================");
        };
    }
}
