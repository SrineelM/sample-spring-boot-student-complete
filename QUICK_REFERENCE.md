# QUICK REFERENCE GUIDE - Spring Boot Student v2.0

## Interview Cheat Sheet

### 🔴 BEAN LIFECYCLE
```
Constructor → Setter Injection → @PostConstruct → Ready → @PreDestroy → Destroyed
```
**Key Files**: `BeanLifecycleDemo.java`

### 🟠 TRANSACTIONS
```
REQUIRED (join)  → REQUIRES_NEW (separate) → NESTED (savepoint)
       ↓
Declarative: @Transactional
Programmatic: TransactionTemplate
```
**Key Files**: `TransactionManagementDemo.java`, `UserService.java`

### 🟡 EVENTS
```
Event Published → @EventListener (sync) → @Async (separate thread)
```
**Key Files**: `UserCreatedEvent.java`, `UserEventPublisher.java`, `UserEventListeners.java`

### 🟢 AOP
```
@Around (PJP) → Method Control
      ↓
@Before → @After → @AfterReturning → @AfterThrowing
```
**Key Files**: `PerformanceMonitoringAspect.java`

### 🔵 SECURITY
```
JWT: client sends token in header
Session: server stores in memory
```
**Formula**: `JWT best for microservices, Session best for monoliths`  
**Key Files**: `JwtTokenProvider.java`

### 🟣 CACHING
```
Cache Miss → Query DB → Store in cache → Return
Cache Hit → Return from memory (10-100x faster)
```
**Monitor**: `/actuator/metrics/cache.hits` and `.misses`  
**Key Files**: `UserService.java`, `application.yml`

---

## Performance Tuning Checklist

### ✅ Connection Pool
```yaml
hikari:
  maximum-pool-size: 20      # (CPU cores × 2) + spare
  minimum-idle: 5            # Pre-warm
  max-lifetime: 1800000      # 30 min
```

### ✅ Hibernate Batch
```yaml
hibernate:
  jdbc:
    batch_size: 20           # Batch inserts/updates
    fetch_size: 50           # Rows per round trip
```

### ✅ JVM GC
```bash
-XX:+UseG1GC \
-XX:MaxGCPauseMillis=200 \
-XX:+UseStringDeduplication \
-Xms512m -Xmx1024m
```

### ✅ Thread Pools
```yaml
task:
  execution:
    pool:
      core-size: 5           # Min threads
      max-size: 10           # Max threads
      queue-capacity: 100    # Queue when full
```

### ✅ Cache
```yaml
caffeine:
  spec: "maximumSize=1000,expireAfterWrite=10m"
```

---

## Common Interview Questions & Answers

### Q1: What's the difference between @Component, @Service, @Repository?
**A**: Same functionally; semantic. Use @Service for business logic, @Repository for data access, @Component for generic beans.

### Q2: Explain @Transactional.
**A**: Spring proxy intercepts method, starts TX before execution, commits/rolls back after. Fails on RuntimeException by default.

### Q3: What's N+1 query problem?
**A**: 1 query for entity + N queries in loop for relations = N+1 total. Fix: eager load, JOIN FETCH, or batch fetching.

### Q4: How does AOP work?
**A**: Spring creates proxy around bean. Proxy intercepts calls, applies advice (logging, TX, security), calls actual method via PJP.proceed().

### Q5: Difference between JWT and session?
**A**: JWT: Stateless, token has all data, scales well but hard revoke. Session: Stateful, server stores, easy revoke but doesn't scale.

### Q6: What's circuit breaker pattern?
**A**: Fails fast when service down. States: CLOSED (normal), OPEN (failing, reject requests), HALF_OPEN (testing recovery).

### Q7: @Async vs @Scheduled?
**A**: @Async: Run method in thread pool. @Scheduled: Run method on schedule (fixedRate or fixedDelay).

### Q8: How to prevent lazy loading exception?
**A**: Eager load associations, use JOIN FETCH, or keep TX open (risky - OSIV anti-pattern).

### Q9: Cache invalidation strategies?
**A**: TTL (time-based), Event-based (@CacheEvict), LRU (least recently used).

### Q10: GC tuning for low-latency?
**A**: Use G1GC, set MaxGCPauseMillis (target pause time), monitor with jstat, balance throughput vs latency.

---

## Architecture Decision Matrix

| Feature | Use Case | Example |
|---------|----------|---------|
| **@Transactional** | DB operations | `@Transactional public void createUser()` |
| **@Async** | Long-running tasks | `@Async public void sendEmail()` |
| **Event** | Decouple side effects | User created → send email event |
| **AOP** | Cross-cutting logic | Performance monitoring, tracing |
| **WebSocket** | Real-time bidirectional | Chat, notifications, live updates |
| **CircuitBreaker** | Resilience | External API calls that may fail |
| **Cache** | Reduce DB load | `@Cacheable public List<User> listUsers()` |
| **JWT** | Stateless auth | REST APIs, microservices |
| **Session** | Stateful auth | Monolithic web apps |
| **Batch** | Bulk operations | Insert 1000 users efficiently |

---

## Code Snippets

### @Transactional with Propagation
```java
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void independentTx() {
    // Always creates new TX; doesn't affect caller's TX
}
```

### @Async Method
```java
@Async
public void sendEmailAsync(String email) {
    // Runs in separate thread; returns immediately
}
```

### Event Publishing
```java
@Autowired ApplicationEventPublisher eventPublisher;

eventPublisher.publishEvent(new UserCreatedEvent(this, user));
// Listeners called synchronously or @Async
```

### AOP Logging
```java
@Around("execution(* com.example.demo.service.*.*(..))")
public Object logPerformance(ProceedingJoinPoint pjp) throws Throwable {
    long start = System.currentTimeMillis();
    try {
        Object result = pjp.proceed();
        log.info("Completed in {} ms", System.currentTimeMillis() - start);
        return result;
    } catch (Throwable ex) {
        log.error("Error in {} ms: {}", System.currentTimeMillis() - start, ex);
        throw ex;
    }
}
```

### Resilience Pattern
```java
@Retry(name = "externalService")
@CircuitBreaker(name = "default", fallbackMethod = "fallback")
public String callExternalService() {
    // Retried 3x; circuit opens after 50% failure rate
}

public String fallback(Throwable ex) {
    return "FALLBACK: " + ex.getMessage();
}
```

### Cache Usage
```java
@Cacheable(value = "usersCache")
public List<User> listUsers() {
    // First call: queries DB, stores in cache
    // Subsequent calls: returned from cache
}

@CacheEvict(value = "usersCache", allEntries = true)
public User createUser(User u) {
    // Creates user, invalidates entire cache
}
```

---

## Monitoring Commands

### JVM Metrics
```bash
jstat -gc <pid> 1000           # GC stats every 1 sec
jcmd <pid> GC.class_histogram   # Class memory usage
jcmd <pid> VM.system_properties # System properties
jcmd <pid> Thread.print > threads.txt  # Thread dump
```

### Spring Actuator
```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/metrics
curl http://localhost:8080/actuator/prometheus
```

### Docker & Kubernetes
```bash
docker logs -f <container>
kubectl logs -f deployment/spring-boot-app
kubectl top pods                # CPU, memory usage
kubectl describe pod <pod-name> # Pod events, errors
```

---

## Files Map

| Topic | File | Lines | Key Content |
|-------|------|-------|-------------|
| Bean Lifecycle | `BeanLifecycleDemo.java` | 140 | 5-phase lifecycle |
| Transactions | `TransactionManagementDemo.java` | 230 | 7 propagation levels |
| Events | `UserEventListeners.java` | 90 | @EventListener, @Async |
| AOP | `PerformanceMonitoringAspect.java` | 200 | @Around, PJP patterns |
| WebSocket | `WebSocketConfig.java` | 80 | STOMP setup |
| Security | `JwtTokenProvider.java` | 180 | JWT generation/validation |
| Config | `application.yml` | 480 | Performance tuning |
| Deploy | `Dockerfile` | 90 | Multi-stage build |
| K8s | `k8s-deployment.yaml` | 450 | Production manifest |
| Service | `UserService.java` | 160 | Events + Resilience |
| Main | `DemoApplication.java` | 150 | Startup logging |
| Doc | `README.md` | 1500+ | Complete guide |

---

## Performance Red Flags 🚩

| Issue | Symptom | Fix |
|-------|---------|-----|
| **N+1 queries** | Slow on list endpoints | JOIN FETCH, eager load |
| **Connection exhaustion** | Connection timeout errors | Increase pool size, reduce idle timeout |
| **Memory leak** | OutOfMemoryError | Profile with JFR, check circular refs |
| **Thread pool saturation** | Request timeouts | Increase pool size or reduce load |
| **Slow GC pauses** | Occasional latency spikes | Tune heap, use G1GC |
| **Cache misses** | High DB load despite cache | Review cache key strategy |
| **Open circuit** | External service down | Check service health, manual reset |
| **Slow startup** | Takes > 30 seconds | Profile with JFR, use @Lazy |

---

## Docker/K8s Checklist

- ✅ Multi-stage Dockerfile (small size)
- ✅ JVM flags tuned (G1GC, heap)
- ✅ Health checks configured
- ✅ Resource limits set (requests, limits)
- ✅ Graceful shutdown (terminationGracePeriodSeconds)
- ✅ Pod anti-affinity (spread across nodes)
- ✅ Rolling updates zero-downtime (maxSurge, maxUnavailable)
- ✅ HPA configured (min/max replicas)
- ✅ Security context (non-root user)
- ✅ Logs mounted (for debugging)

---

## Interview Talking Points

1. **Microservices vs Monolith**: Use JWT for microservices, session for monoliths
2. **Scalability**: StatelessTX, caching, async processing, horizontal scaling
3. **Resilience**: Circuit breaker, retry, bulkhead (Resilience4j patterns)
4. **Performance**: Pool tuning, batch operations, N+1 prevention, GC optimization
5. **Deployment**: Docker containerization, K8s orchestration, zero-downtime updates
6. **Monitoring**: Metrics (Prometheus), logs, distributed tracing, health checks
7. **Security**: JWT stateless auth, method-level security, encrypted secrets
8. **Testing**: @Transactional(propagation=NEVER) for test isolation, mocking

---

## Quick Learning Path

**1 hour**: Read README "What You'll Learn" section  
**2 hours**: Study DemoApplication.java + BeanLifecycleDemo.java  
**3 hours**: Explore TransactionManagementDemo.java + UserService.java  
**2 hours**: Review PerformanceMonitoringAspect.java + WebSocketController.java  
**2 hours**: Analyze k8s-deployment.yaml + Dockerfile  
**1 hour**: Review interview Q&A throughout project  
**Total: 11 hours** for comprehensive understanding

---

## Version Info
- **Spring Boot**: 3.2.6+
- **Java**: 17+
- **Gradle**: 7.0+
- **Docker**: Latest
- **Kubernetes**: 1.20+

---

**Happy Learning! 🚀**  
**Use this as a reference guide, not a memorization tool.**  
**Understanding the "why" matters more than remembering the "what".**
