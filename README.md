# Spring Boot Student — Complete Sample (Enhanced v2.0)

**A Comprehensive Educational Reference for Beginners, Advanced Users, and Interview Preparation**

This is a production-informed Spring Boot project designed to teach core concepts with extensive inline comments, advanced patterns, and real-world deployment strategies.

---

## 📚 Table of Contents

1. [What You'll Learn](#what-youll-learn)
2. [Project Structure](#project-structure)
3. [Key Features & Interview Topics](#key-features--interview-topics)
4. [Quick Start](#quick-start)
5. [API Endpoints](#api-endpoints)
6. [Security & Authentication](#security--authentication)
7. [Performance Tuning](#performance-tuning)
8. [Docker & Kubernetes](#docker--kubernetes)
9. [Interview Q&A Guide](#interview-qa-guide)
10. [Concurrency & Threading](#concurrency--threading)
11. [Memory Optimization](#memory-optimization)
12. [Monitoring & Observability](#monitoring--observability)

---

## What You'll Learn

### ✅ Core Spring Concepts
- **Bean Lifecycle** (`BeanLifecycleDemo.java`): @PostConstruct, @PreDestroy, InitializingBean, DisposableBean
- **Dependency Injection**: Constructor, setter, and field injection patterns
- **Application Startup**: Auto-configuration, fast startup optimization, ApplicationRunner
- **Configuration**: Properties, YAML profiles, environment variables

### ✅ Data Access & Transactions
- **Spring Data JPA**: CRUD repositories, query methods, pagination
- **Declarative Transactions**: @Transactional, isolation levels, timeout
- **Programmatic Transactions**: TransactionTemplate for complex scenarios
- **Transaction Propagation**: REQUIRED, REQUIRES_NEW, NESTED patterns
- **Caching**: Caffeine in-memory cache, @Cacheable, @CacheEvict
- **Connection Pooling**: HikariCP tuning for performance

### ✅ Web & Security
- **Spring MVC**: REST controllers, request mapping, response entities
- **Spring Security**: In-memory users, method-level security (@PreAuthorize)
- **JWT Tokens**: Stateless authentication, token generation/validation
- **CORS & Cross-Origin**: Handling browser same-origin restrictions
- **Password Security**: BCrypt hashing (integrate in production)

### ✅ Advanced Patterns
- **Aspect-Oriented Programming (AOP)**: @Around, @Before, @AfterReturning, @AfterThrowing
- **ProceedingJoinPoint**: Full control over method interception, performance monitoring
- **Event-Driven Architecture**: Custom events, @EventListener, @Async listeners
- **Reactive Programming**: Project Reactor (Mono, Flux), backpressure, SSE streams
- **WebSocket Communication**: Real-time bidirectional messaging via STOMP

### ✅ Resilience & Fault Tolerance
- **Circuit Breaker**: Fail-fast pattern for unreliable services (Resilience4j)
- **Retry Pattern**: Exponential backoff, configurable retry logic
- **Bulkhead Pattern**: Concurrent call limiting (prevent resource exhaustion)
- **Fallback Strategy**: Graceful degradation when services fail

### ✅ Performance & Optimization
- **Connection Pool Tuning**: HikariCP max-pool-size, min-idle, timeouts
- **Hibernate Batch Operations**: batch_size for insert/update efficiency
- **GC Optimization**: G1GC configuration, -XX:MaxGCPauseMillis tuning
- **Thread Pool Configuration**: @Async, @Scheduled thread management
- **Memory Optimization**: String deduplication, heap sizing, off-heap considerations
- **Query Optimization**: N+1 problem, eager loading, batch fetching

### ✅ Deployment & Infrastructure
- **Docker**: Multi-stage builds, JVM tuning, layer caching, health checks
- **Kubernetes**: Deployments, services, health probes, HPA auto-scaling
- **Graceful Shutdown**: SIGTERM handling, in-flight request completion
- **Resource Limits**: CPU/memory requests and limits for pod scheduling
- **Security Context**: Non-root user execution, read-only file systems

### ✅ Monitoring & Observability
- **Spring Actuator**: Health checks, metrics, environment inspection
- **Prometheus Integration**: Metrics export for time-series monitoring
- **JVM Monitoring**: Thread dumps, GC statistics, memory analysis
- **Application Metrics**: Request count, latency, cache hit rates, error rates

---

## Project Structure

```
sample-spring-boot-student-complete/
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── DemoApplication.java              # Main entry point with detailed comments
│   │   │   ├── aop/
│   │   │   │   ├── PerformanceMonitoringAspect.java  # @Around, ProceedingJoinPoint patterns
│   │   │   │   └── RepositoryTracingAspect.java      # Repository method tracing
│   │   │   ├── config/
│   │   │   │   ├── CacheConfig.java             # Caffeine cache configuration
│   │   │   │   └── WebSocketConfig.java         # STOMP WebSocket endpoints
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java          # JWT token generation
│   │   │   │   ├── UserController.java          # REST endpoints for users
│   │   │   │   ├── ReactiveController.java      # Reactive streams, SSE
│   │   │   │   └── WebSocketController.java     # WebSocket chat/notifications
│   │   │   ├── event/
│   │   │   │   ├── UserCreatedEvent.java        # Custom application event
│   │   │   │   ├── UserEventPublisher.java      # Event publisher
│   │   │   │   └── UserEventListeners.java      # @EventListener handlers, @Async
│   │   │   ├── external/
│   │   │   │   ├── ExternalClient.java          # HTTP client simulation
│   │   │   │   └── ExternalService.java         # With Resilience4j patterns
│   │   │   ├── health/
│   │   │   │   └── CustomHealthIndicator.java   # Custom health probe
│   │   │   ├── lifecycle/
│   │   │   │   └── BeanLifecycleDemo.java       # Bean lifecycle demonstration
│   │   │   ├── messaging/
│   │   │   │   └── MessageProducer.java         # JMS/Kafka placeholder
│   │   │   ├── model/
│   │   │   │   └── User.java                    # JPA entity
│   │   │   ├── repo/
│   │   │   │   └── UserRepository.java          # Spring Data repository
│   │   │   ├── security/
│   │   │   │   ├── AuthenticationManagerProvider.java  # Auth manager
│   │   │   │   ├── JwtTokenProvider.java        # JWT generation/validation
│   │   │   │   └── SecurityConfig.java          # Security configuration
│   │   │   ├── service/
│   │   │   │   ├── UserService.java             # Business logic with @Transactional
│   │   │   │   ├── TransactionManagementDemo.java  # TX propagation patterns
│   │   │   │   └── ExternalService.java         # External calls with resilience
│   │   │   └── tasks/
│   │   │       └── ScheduledTasks.java          # @Scheduled background tasks
│   │   └── resources/
│   │       ├── application.yml                  # Configuration with tuning comments
│   │       └── data.sql                         # Sample data initialization
│   └── test/
│       └── java/.../DemoApplicationTests.java   # Test example
├── Dockerfile                  # Multi-stage build, JVM tuning, health checks
├── k8s-deployment.yaml         # Kubernetes manifests with best practices
├── build.gradle                # Gradle with Spring Boot dependencies
└── README.md                   # This file
```

---

## Key Features & Interview Topics

### 1. Bean Lifecycle Management
**File**: `src/main/java/com/example/demo/lifecycle/BeanLifecycleDemo.java`

**Concepts**:
- Phase 1: Constructor instantiation
- Phase 2: Dependency injection
- Phase 3: @PostConstruct initialization
- Phase 4: @PreDestroy cleanup
- Phase 5: InitializingBean/DisposableBean interfaces (legacy)

**Interview Q&A**:
- *Q: What's the difference between @PostConstruct and InitializingBean.afterPropertiesSet()?*
  - A: @PostConstruct is JSR-250 standard (portable); afterPropertiesSet is Spring-specific (legacy). Both called after DI. Prefer @PostConstruct.
  
- *Q: When might bean initialization fail silently?*
  - A: If @PostConstruct throws exception, bean still registered (broken). Catch exceptions or let propagate to fail-fast.

- *Q: What's the purpose of @PreDestroy?*
  - A: Clean up resources (close DB connections, stop threads, release file handles) before app shutdown. Must be fast (respects graceful shutdown timeout).

### 2. Transaction Management (Declarative & Programmatic)
**File**: `src/main/java/com/example/demo/service/TransactionManagementDemo.java`

**Concepts**:
- Declarative: @Transactional (preferred, cleaner, proxy-based)
- Programmatic: TransactionTemplate (more control, verbose)
- Propagation levels: REQUIRED, REQUIRES_NEW, NESTED, SUPPORTS, MANDATORY, NOT_SUPPORTED, NEVER
- Isolation levels: READ_UNCOMMITTED, READ_COMMITTED, REPEATABLE_READ, SERIALIZABLE
- Rollback rules: RuntimeException default, checked exceptions with rollbackFor

**Interview Q&A**:
- *Q: What's the difference between PROPAGATION_REQUIRED and PROPAGATION_REQUIRES_NEW?*
  - A: REQUIRED joins existing TX; REQUIRES_NEW always creates new (suspends existing). Use REQUIRED for most cases; REQUIRES_NEW for independent operations (audit logging).

- *Q: When does @Transactional NOT work?*
  - A: Private methods (proxy can't intercept), self-invocation (proxy bypassed), non-Spring beans, early state checks in constructor.

- *Q: What's the performance cost of transactions?*
  - A: DB connection acquisition, isolation level setup, lock management, commit/rollback I/O. Minimize scope: don't include read-only ops if not needed.

- *Q: Can nested transactions rollback independently?*
  - A: Only with PROPAGATION_NESTED (savepoint-based). Parent can catch exception; nested rolls back to savepoint, parent continues.

### 3. Application Events (Event-Driven Architecture)
**Files**: `src/main/java/com/example/demo/event/*.java`

**Concepts**:
- Custom ApplicationEvent subclass
- ApplicationEventPublisher for sending events
- @EventListener annotation for handlers
- @Async for non-blocking listeners
- Observer pattern: Loose coupling, decoupling side effects

**Interview Q&A**:
- *Q: Event-driven vs Request-response?*
  - A: Request-response: Caller waits (sync, tight coupling). Event-driven: Caller publishes, continues (async, loose coupling).

- *Q: When should listeners be @Async?*
  - A: Async for slow I/O (email, external APIs, heavy processing). Sync for fast in-memory ops (cache updates, metrics). Don't block main request!

- *Q: How to handle listener failures?*
  - A: By default, exception propagates to publisher. Use try-catch in listener for graceful handling, or configure error handler.

### 4. Aspect-Oriented Programming (AOP)
**File**: `src/main/java/com/example/demo/aop/PerformanceMonitoringAspect.java`

**Concepts**:
- Join points: Specific execution points (method calls, field access)
- Pointcuts: Expressions selecting join points (execution, call, within, @annotation, args, target)
- Advice types: @Before, @After, @AfterReturning, @AfterThrowing, @Around
- ProceedingJoinPoint: Full control over execution in @Around
- Weaving: Spring uses runtime proxy weaving

**Interview Q&A**:
- *Q: What's the difference between @Around and @Before/@After?*
  - A: @Around wraps method (full control, can modify args/return). @Before/@After execute before/after (less control). @Around more powerful but overhead.

- *Q: How does Spring implement AOP?*
  - A: JDK Dynamic Proxy (if interface) or CGLIB (if class). Creates proxy wrapping real bean. Real method in pjp.proceed().

- *Q: What are AOP limitations?*
  - A: Only Spring beans, self-invocation bypasses proxy, private methods not intercepted, performance overhead (1-5% per call).

- *Q: What's ProceedingJoinPoint?*
  - A: Object in @Around advice providing: proceed() (invoke method), getArgs(), getSignature(), getTarget(). Full control over method execution.

### 5. WebSocket (Real-Time Communication)
**Files**: `src/main/java/com/example/demo/config/WebSocketConfig.java`, `src/main/java/com/example/demo/controller/WebSocketController.java`

**Concepts**:
- WebSocket protocol: Full-duplex over TCP (persistent connection)
- STOMP: Higher-level protocol over WebSocket (frames, subscriptions, routing)
- Endpoints and message brokers
- Pub-Sub architecture

**Interview Q&A**:
- *Q: WebSocket vs SSE vs Polling?*
  - A: WebSocket: Full-duplex, lower latency, complex (chat, games). SSE: Server→Client, simpler, auto-reconnect (notifications, feeds). Polling: Works everywhere, inefficient.

- *Q: How to scale WebSocket across servers?*
  - A: Use external broker (RabbitMQ, Redis, ActiveMQ). Never use enableSimpleBroker in production (single-server only).

- *Q: How to handle WebSocket security?*
  - A: CORS handling, authentication (HandshakeInterceptor), WSS (WebSocket Secure = over TLS), token validation on STOMP CONNECT.

### 6. Reactive Programming (Project Reactor)
**File**: `src/main/java/com/example/demo/controller/ReactiveController.java`

**Concepts**:
- Mono: 0..1 elements (like Optional)
- Flux: 0..N elements (like Stream, lazy)
- Non-blocking: No threads blocked waiting
- Backpressure: Consumer signals demand; producer respects
- Operators: map, flatMap, filter, merge, zip, etc.

**Interview Q&A**:
- *Q: Advantages of reactive?*
  - A: Better resource utilization (fewer threads), scalability for I/O-heavy apps, responsive under load, backpressure handling.

- *Q: When NOT to use reactive?*
  - A: CPU-bound tasks (no benefit), simple sync APIs, small teams (complexity), most monoliths.

- *Q: What's backpressure?*
  - A: Consumer signals how many items it can handle. Producer doesn't emit more until demand exists. Prevents producer overwhelming consumer.

### 7. Security & JWT
**File**: `src/main/java/com/example/demo/security/JwtTokenProvider.java`

**Concepts**:
- JWT structure: header.payload.signature
- Stateless authentication (no session storage)
- Token generation, validation, expiration
- Refresh token pattern

**Interview Q&A**:
- *Q: JWT vs Session-based?*
  - A: JWT: Stateless, scalable, mobile-friendly, but token revocation hard. Session: Stateful, small per-request, but doesn't scale.

- *Q: Can you modify JWT?*
  - A: Yes, but signature becomes invalid. Server MUST verify signature to detect tampering. Unverified token = useless.

- *Q: How to handle token expiration?*
  - A: Access tokens short-lived (15 min); refresh tokens long-lived (7 days). After expiration, use refresh or re-login.

- *Q: Where to store JWT?*
  - A: localStorage (XSS vulnerable), sessionStorage (safer, lost on close), httpOnly cookie (XSS-proof but CSRF concern).

---

## Quick Start

### Requirements
- Java 17+
- Gradle 7.0+
- Docker (optional, for containerization)
- Kubernetes cluster (optional, for deployment)

### Local Development

```bash
# 1. Clone or download project
cd sample-spring-boot-student-complete

# 2. Build with Gradle
./gradlew clean build

# 3. Run application
./gradlew bootRun

# Expected startup output:
# ============================================================
# Spring Boot Application Started Successfully!
# ============================================================
```

### Run with Docker

```bash
# Build Docker image
docker build -t spring-boot-app:latest .

# Run container
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e JAVA_OPTS="-XX:+UseG1GC -Xms512m -Xmx1024m" \
  spring-boot-app:latest

# Test endpoint
curl http://localhost:8080/api/users
```

### Deploy to Kubernetes

```bash
# Apply Kubernetes manifests
kubectl apply -f k8s-deployment.yaml

# Verify deployment
kubectl get pods
kubectl get svc
kubectl logs -f deployment/spring-boot-app

# Test service
kubectl port-forward svc/spring-boot-app-service 8080:8080
curl http://localhost:8080/api/users
```

---

## API Endpoints

### Users Management

```
GET    /api/users                 List all users (cached)
POST   /api/users                 Create user (triggers event, evicts cache)
GET    /reactive/users            List users reactively (Mono/Flux)
```

### Authentication & Security

```
POST   /auth/login                Login (username, password) → JWT token
       Body: username=student&password=password
       
GET    /api/users/secure/hello    Protected endpoint (requires JWT in header)
       Header: Authorization: Bearer <token>
```

### Reactive & Real-Time

```
GET    /reactive/stream           Server-Sent Events (SSE) stream
WS     /ws-chat                   WebSocket chat (STOMP)
       Subscribe: /topic/messages
       Send to: /app/chat
       
WS     /ws-notifications          WebSocket notifications (STOMP)
```

### Monitoring & Health

```
GET    /actuator/health           Health check (used by K8s liveness probe)
GET    /actuator/health/liveness  App running? (true/false)
GET    /actuator/health/readiness App ready? (true/false)
GET    /actuator/metrics          All metrics (CPU, memory, requests, etc.)
GET    /actuator/prometheus       Prometheus-format metrics
GET    /actuator/env              Environment properties
GET    /actuator/configprops      Configuration properties
GET    /actuator/threaddump       Thread dump (debugging)
```

---

## Security & Authentication

### Default Credentials (In-Memory Users)

```
Username: student     Password: password     Roles: ROLE_USER
Username: admin       Password: adminpass    Roles: ROLE_ADMIN
```

### JWT Token Example

```bash
# 1. Login and get token
TOKEN=$(curl -X POST http://localhost:8080/auth/login \
  -d "username=student&password=password" \
  -s | jq -r '.token')

# 2. Use token in protected endpoint
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/users/secure/hello

# 3. Decode JWT (for inspection)
# Visit https://jwt.io and paste token
```

### Security Best Practices (Production Checklist)

- ✅ Use HTTPS (TLS 1.2+) for all endpoints
- ✅ Set strong JWT secret (256+ bits); use vault for storage
- ✅ Implement rate limiting to prevent brute-force
- ✅ Use httpOnly, secure, sameSite=Strict cookies for tokens
- ✅ Hash passwords with BCrypt (never plain-text)
- ✅ Validate and sanitize all inputs (prevent SQL injection, XSS)
- ✅ Implement CSRF tokens for state-changing operations
- ✅ Use CORS carefully (don't allow all origins)
- ✅ Log security events (failed auth, suspicious activity)
- ✅ Regular dependency updates (watch for CVEs)

---

## Performance Tuning

### Connection Pool Optimization (HikariCP)

```yaml
datasource:
  hikari:
    maximum-pool-size: 20    # Tune: (CPU cores × 2) + spare connections
    minimum-idle: 5          # Warm up connections (avoid slow startup)
    connection-timeout: 30s  # Fail fast if can't get connection
    max-lifetime: 30m        # Prevent stale connections
```

**Interview Q&A**:
- *Q: How to determine optimal pool size?*
  - A: Formula: (CPU cores × 2) + spare. Example: 4 cores → 10 pool size. Test under load; monitor /actuator/metrics/hikari* metrics.

### Hibernate Batch Operations

```yaml
jpa:
  properties:
    hibernate:
      jdbc:
        batch_size: 20       # Batch inserts/updates (fewer DB round trips)
        fetch_size: 50       # Rows fetched per query (fewer round trips)
```

**Interview Q&A**:
- *Q: What's N+1 query problem?*
  - A: Query 1 entity; then query N related entities in loop. Total: 1 + N queries. Solution: Eager load associations with @OneToMany(fetch = FetchType.EAGER) or @Query with JOIN FETCH.

### JVM Garbage Collection Tuning

```bash
# Development: Small heap, frequent GC
java -Xms512m -Xmx1024m -XX:+UseG1GC app.jar

# Production: Large heap, predictable latency
java -Xms4g -Xmx8g -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:+ParallelRefProcEnabled \
  -XX:+UseStringDeduplication \
  app.jar
```

**JVM Flags Explained**:
- `-Xms`: Minimum heap (set = -Xmx to prevent resizing pauses)
- `-Xmx`: Maximum heap (adjust based on container/server memory)
- `-XX:+UseG1GC`: G1 Garbage Collector (low-latency, large heaps)
- `-XX:MaxGCPauseMillis=200`: Target 200ms pause time (lower = more frequent GCs)
- `-XX:+UseStringDeduplication`: Deduplicate String objects (save memory ~10-20%)
- `-XX:+ParallelRefProcEnabled`: Parallel reference processing (faster GC)

**Monitor GC**:
```bash
jstat -gc <pid> 1000       # Print GC stats every 1 second
jcmd <pid> GC.class_histogram  # Class memory usage
jflightrecorder recording=30s filename=recording.jfr  # Java Flight Recorder (production profiling)
```

### Thread Pool Configuration

```yaml
task:
  execution:
    pool:
      core-size: 5      # Min threads (always kept warm)
      max-size: 10      # Max threads (under load)
      queue-capacity: 100  # Queue size when all threads busy
  scheduling:
    pool:
      size: 5           # Fixed pool for @Scheduled tasks
```

**Interview Q&A**:
- *Q: What happens when thread pool is exhausted?*
  - A: New tasks queue up. If queue full, throws RejectedExecutionException (app crashes). Monitor /actuator/metrics/executor* to detect saturation.

### Caching Strategy

```yaml
cache:
  caffeine:
    spec: "maximumSize=1000,expireAfterWrite=10m,recordStats"
```

**Interview Q&A**:
- *Q: When to use cache?*
  - A: Read-heavy data, expensive computation, stable data. Monitor hit rate via /actuator/metrics/cache.gets. Low hit rate = poor cache strategy.

- *Q: Cache invalidation challenges?*
  - A: Two hard problems: naming and cache invalidation. Common strategies: TTL (time-based), event-based (@CacheEvict), LRU (least recently used).

---

## Docker & Kubernetes

### Dockerfile Overview

**Multi-stage build benefits**:
1. Builder stage: Has compiler, build tools (large)
2. Runtime stage: Only JDK + JAR (small)
3. Result: 200-300MB instead of 1GB+

**JVM Tuning in Container**:
```dockerfile
ENV JVM_OPTS="-XX:+UseG1GC -XX:MaxGCPauseMillis=200 -Xms512m -Xmx1024m"
```

### Kubernetes Deployment Features

**Zero-downtime Rolling Updates**:
```yaml
strategy:
  rollingUpdate:
    maxSurge: 1        # 1 extra pod during update
    maxUnavailable: 0  # 0 pods down (maintain availability)
```

**Health Probes**:
- `startupProbe`: Is app initializing? (300s max)
- `livenessProbe`: Is app running? (restart if failed)
- `readinessProbe`: Is app ready? (remove from LB if failed)

**Auto-Scaling (HPA)**:
```yaml
metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        averageUtilization: 70  # Scale up if > 70%, down if < 70%
```

**Resource Limits**:
```yaml
resources:
  requests:
    cpu: 250m        # Guaranteed
    memory: 512Mi
  limits:
    cpu: 500m        # Max (throttled)
    memory: 1024Mi   # Max (OOMKilled if exceeded)
```

---

## Interview Q&A Guide

### Beginner Questions

**Q1: What's a Spring Bean?**
A: Object managed by Spring (created, dependency-injected, stored in ApplicationContext). Marked by @Component, @Service, @Repository, @Controller, @Bean. Spring controls lifecycle (creation, dependencies, destruction).

**Q2: What's the difference between @Component, @Service, @Repository?**
A: Same functionally; semantic difference. @Component: Generic bean. @Service: Business logic. @Repository: Data access (adds exception translation). Use for clarity.

**Q3: What's @Autowired?**
A: Field or constructor annotation; Spring injects dependency. Prefers constructor injection (dependencies explicit, immutable). Avoids circular dependencies better.

**Q4: How does @Transactional work?**
A: Spring creates proxy wrapping bean. Proxy intercepts method calls, starts TX before call, commits/rolls back after. Only works on Spring beans via proxy invocation (self-invocation bypasses proxy).

**Q5: What's the difference between @RestController and @Controller?**
A: @RestController = @Controller + @ResponseBody (returns JSON/XML, not view). @Controller returns view name (JSP, Thymeleaf).

### Intermediate Questions

**Q6: Explain Spring Security flow.**
A: Request → SecurityFilterChain → Authentication filters → AuthenticationManager → UserDetailsService → AuthenticationProvider → GrantedAuthorities → Access decision (authorized/denied).

**Q7: What's the difference between @Secured and @PreAuthorize?**
A: @Secured: Spring Security annotation, simpler. @PreAuthorize: SpEL (Spring Expression Language) support, more flexible. @PreAuthorize("hasRole('ADMIN')").

**Q8: How does Spring Data JPA handle pagination?**
A: Repository returns Page<T> (metadata: totalPages, totalElements). Client passes Pageable (page number, size, sort). Reduces memory (fetch N records at a time).

**Q9: What's the N+1 query problem and how to fix?**
A: Query 1 entity; then query N related entities in loop (1 + N = N+1 queries). Fix: Use JOIN FETCH in @Query or Specification, or @OneToMany(fetch=EAGER).

**Q10: Explain Spring AOP and when to use.**
A: AOP intercepts method calls via proxy to apply cross-cutting logic (logging, security, transactions). Use for concerns spanning multiple classes. Don't use for business logic (use service layer).

### Advanced Questions

**Q11: Explain transaction propagation levels with examples.**
A: REQUIRED (join if exists, create if not), REQUIRES_NEW (always create new), NESTED (savepoint in DB), SUPPORTS (use if exists, else no TX), MANDATORY (must exist), NOT_SUPPORTED (suspend), NEVER (must not exist).

**Q12: What's the difference between session-based and JWT authentication?**
A: Session: Stateful (server stores sessions), small per-request, easy revocation. JWT: Stateless (token has all info), larger per-request, hard revocation, scales better.

**Q13: How to prevent lazy loading exceptions (LazyInitializationException)?**
A: Eager load associations (@OneToMany(fetch=EAGER)), use Hibernate.initialize(entity.getRelated()), or keep TX open in controller (risky - OSIV antipattern).

**Q14: Explain Spring Cloud vs Spring Boot.**
A: Spring Boot: Standalone application (one JVM). Spring Cloud: Distributed systems (multiple services, service discovery, config, routing, circuit breaker).

**Q15: What's @Async and how does it work?**
A: Marks method to run in separate thread (from TaskExecutor pool). Spring creates proxy intercepting calls, submits to thread pool. Returns CompletableFuture or void.

### Performance & Optimization

**Q16: How to identify N+1 queries?**
A: Enable Hibernate logging (org.hibernate.SQL=DEBUG). In logs, look for repeated queries in loop. Use query counter in test (@Test(expectedQueries=1)).

**Q17: What's the impact of thread pool on performance?**
A: Too small: Tasks queue up, latency increases. Too large: Memory overhead, context switching. Optimal: CPU cores × 2 (for I/O-bound tasks).

**Q18: How to tune GC for low-latency application?**
A: Use G1GC (-XX:+UseG1GC), set MaxGCPauseMillis to target (e.g., 200ms). Monitor GC with JFR. Balance between pause time and throughput.

**Q19: What's the difference between hot-path and cold-path optimization?**
A: Hot-path: Frequently executed (profile & optimize). Cold-path: Rarely executed (optimize for readability, not speed). Premature optimization on cold-paths wastes effort.

**Q20: How to scale a monolithic Spring Boot app?**
A: Vertical scaling (bigger machine), horizontal scaling (multiple instances behind LB), read replicas, caching, async processing, database optimization, microservices architecture.

---

## Concurrency & Threading

### Thread Pools for @Async

**Configuration** (application.yml):
```yaml
spring.task.execution.pool.core-size: 5   # Always running
spring.task.execution.pool.max-size: 10   # Under load
spring.task.execution.pool.queue-capacity: 100  # Queue when threads busy
```

**Interview Q&A**:
- *Q: What happens if async task throws exception?*
  - A: Exception logged by AsyncExecutor; doesn't propagate to caller. Listener should handle internally.

- *Q: Can I wait for async task completion?*
  - A: Return CompletableFuture<T>; caller calls future.get() to wait. Or use ListenableFuture (Spring).

### Scheduled Tasks

**Configuration**:
```yaml
spring.task.scheduling.pool.size: 5  # Fixed pool for @Scheduled
```

**Interview Q&A**:
- *Q: What if @Scheduled task takes longer than interval?*
  - A: Default (fixedRate): Next execution may skip or overlap (watch out!). Use fixedDelay for sequential execution (wait after completion before next).

### Concurrency Patterns

**1. CompletableFuture (Future with composition)**:
```java
CompletableFuture.supplyAsync(() -> fetchUser(id))
  .thenApply(user -> user.getName())
  .thenAccept(name -> log.info("User: {}", name))
  .exceptionally(ex -> { log.error(...); return null; });
```

**2. Streams (Functional)**:
```java
users.stream()
  .filter(u -> u.isActive())
  .map(u -> u.getName())
  .collect(Collectors.toList());
```

**3. Locks (Explicit synchronization)**:
```java
private final Lock lock = new ReentrantLock();
lock.lock();
try {
  // Critical section
} finally {
  lock.unlock();
}
```

---

## Memory Optimization

### Heap Sizing

**Formula**:
- Development: -Xms512m -Xmx1024m (small, quick startup)
- Production: -Xms4g -Xmx8g (predictable, less resizing)
- Rule: Leave 25-50% for OS, off-heap (code cache, metaspace)

**Interview Q&A**:
- *Q: What causes OutOfMemoryError?*
  - A: Heap full, objects not garbage collected (memory leak). Solution: Increase heap (-Xmx), profile with JProfiler/JFR, check for circular references.

### Off-Heap Memory

**Components**:
- Code cache: Compiled JIT code (~100-300MB)
- Metaspace: Class definitions (~50-200MB)
- Direct ByteBuffers: NIO buffers outside heap
- JVM internals: Threads, GC bookkeeping

**Optimization**:
- Use DirectByteBuffer for large buffers (off-heap, faster I/O)
- Monitor code cache: `jcmd <pid> GC.class_histogram | head -20`
- Avoid class reloading (hot reload tools generate metaspace pressure)

### String Deduplication

**Flag**: `-XX:+UseStringDeduplication`

**Benefit**: Deduplicates identical strings (common in web apps with repeated headers, JSON, etc.). Saves 5-20% heap depending on app.

**Trade-off**: Slight CPU overhead during GC (usually worth it).

---

## Monitoring & Observability

### Actuator Endpoints

```
/actuator/health           Overall health (startup, liveness, readiness)
/actuator/metrics          All available metrics
/actuator/prometheus       Prometheus-format metrics (for monitoring)
/actuator/env              Environment variables, config
/actuator/configprops      Configuration properties
/actuator/threaddump       Thread dump (debugging)
/actuator/loggers          Log level management
```

### Key Metrics to Monitor

```
# HTTP requests
http_requests_total        Total requests count
http_request_duration_ms   Request latency (histogram)
http_requests_active       Current active requests

# JVM
jvm_memory_used            Heap/non-heap memory used
jvm_memory_max             Heap/non-heap max
jvm_gc_pause_ms            GC pause time

# Application
cache_hits_total           Cache hits (success rate important)
cache_misses_total         Cache misses
db_connection_active       Active DB connections
db_connection_idle         Idle connections
```

### Prometheus Integration

**Configuration**:
```yaml
management.metrics.export.prometheus.enabled: true
```

**Scrape config** (prometheus.yml):
```yaml
scrape_configs:
  - job_name: 'spring-boot-app'
    static_configs:
      - targets: ['localhost:8080']
    metrics_path: '/actuator/prometheus'
    scrape_interval: 15s
```

**Query examples**:
```
# Request rate
rate(http_requests_total[5m])

# 95th percentile latency
histogram_quantile(0.95, http_request_duration_ms)

# Cache hit rate
rate(cache_hits_total[5m]) / (rate(cache_hits_total[5m]) + rate(cache_misses_total[5m]))
```

---

## Running in Different Environments

### Development (Local)

```bash
./gradlew bootRun

# Logs: DEBUG level
# Cache: Disabled (see changes immediately)
# Database: H2 in-memory
# Startup time: 2-3 seconds
```

### Production (Docker + Kubernetes)

```bash
# Set profile
-Dspring.profiles.active=prod

# JVM tuning
-XX:+UseG1GC -XX:MaxGCPauseMillis=200 -Xms4g -Xmx8g

# Logs: INFO level (reduced I/O)
# Cache: Enabled (Caffeine 1000 entries)
# Database: PostgreSQL/MySQL with connection pooling
# Startup time: 10-30 seconds
```

---

## Notes & Best Practices

1. **Always use constructor injection** over @Autowired field injection (dependencies explicit, testable, immutable)
2. **Keep transactions small** (only DB operations, not business logic)
3. **Use DTOs** for API contracts (decouple API from persistence layer)
4. **Test transactional methods** with @Transactional(propagation=NEVER) to prevent auto-TX rollback in tests
5. **Monitor everything** (metrics, logs, traces) - can't optimize what you don't measure
6. **Profile before optimizing** (JFR, JProfiler) - avoid premature optimization
7. **Use Spring Boot profiles** (@Profile, spring.profiles.active) for environment-specific config
8. **Keep secrets in vault** (never in code or env files) - use HashiCorp Vault, AWS Secrets Manager
9. **Regular dependency updates** (watch for CVEs) - use Spring Security advisories, Snyk, Dependabot
10. **Document your assumptions** - why this architecture? Why caching here? Future devs will thank you

---

## Troubleshooting

### "Lazy initialization exception"
**Cause**: Accessing lazy-loaded association outside TX  
**Fix**: Eager load (@OneToMany(fetch=EAGER)), use JOIN FETCH in query, or keep TX open

### "Connection timeout"
**Cause**: Connection pool exhausted or slow DB  
**Fix**: Increase hikari.maximum-pool-size, check DB queries (slow), add monitoring

### "OutOfMemoryError"
**Cause**: Heap full; memory leak or sizing too small  
**Fix**: Increase -Xmx, profile with JFR, check for circular references, monitor /actuator/metrics/jvm*

### "Circuit breaker open"
**Cause**: External service failing repeatedly (>50% failure rate)  
**Fix**: Check service health, use fallback strategy, manual intervention if one-off issue

### "Slow startup (> 30 seconds)"
**Cause**: Heavy initialization, large classpath, slow DB migration  
**Fix**: Use @Lazy, exclude unnecessary auto-configs, profile startup with JFR, optimize migrations

---

## Additional Resources

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **Spring Framework Docs**: https://spring.io/projects/spring-framework
- **Spring Security Docs**: https://spring.io/projects/spring-security
- **Project Reactor Docs**: https://projectreactor.io/docs
- **Kubernetes Docs**: https://kubernetes.io/docs
- **JVM Performance**: https://docs.oracle.com/javase/17/

---

**Last Updated**: November 2025  
**Version**: 2.0.0 Enhanced  
**Java Version**: 17+  
**Spring Boot Version**: 3.2.6  

Happy learning and good luck with interviews! 🚀
