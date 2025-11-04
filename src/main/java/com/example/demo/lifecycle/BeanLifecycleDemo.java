package com.example.demo.lifecycle;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ============================================================================
 * BEAN LIFECYCLE DEMONSTRATION
 * ============================================================================
 *
 * Spring Bean Lifecycle Phases (in execution order):
 * 1. Instantiation (constructor called)
 * 2. Populate properties (setter injection, @Autowired fields)
 * 3. BeanNameAware.setBeanName()
 * 4. BeanClassLoaderAware.setBeanClassLoader()
 * 5. BeanFactoryAware.setBeanFactory()
 * 6. ApplicationContextAware.setApplicationContext()
 * 7. @PostConstruct annotated method (JSR-250 standard - PREFERRED)
 * 8. InitializingBean.afterPropertiesSet() (Spring interface - legacy)
 * 9. Bean is ready for use and registered in ApplicationContext
 * 10. @PreDestroy annotated method (JSR-250 standard - PREFERRED)
 * 11. DisposableBean.destroy() (Spring interface - legacy)
 *
 * ============================================================================
 * INTERVIEW QUESTIONS & ANSWERS
 * ============================================================================
 *
 * Q1: Why is understanding bean lifecycle important?
 * A: Resource management (DB connections, thread pools), lazy vs eager initialization,
 *    circular dependency detection, proper cleanup to prevent memory leaks.
 *
 * Q2: What's the difference between @PostConstruct and InitializingBean.afterPropertiesSet()?
 * A: @PostConstruct is JSR-250 standard (portable); afterPropertiesSet is Spring-specific (legacy).
 *    Prefer @PostConstruct. Both are called after dependency injection.
 *
 * Q3: When might bean initialization fail silently?
 * A: If @PostConstruct throws exception, the bean still gets registered (but broken).
 *    Use try-catch for graceful degradation or let it propagate to fail-fast.
 *
 * Q4: Can @PostConstruct be called multiple times?
 * A: No. It's called once per bean instance, after all properties are set.
 *
 * Q5: What's the purpose of destroying beans?
 * A: Release resources (close DB connections, thread pools, file handles) before
 *    ApplicationContext shutdown to prevent resource leaks.
 *
 * ============================================================================
 * PERFORMANCE IMPACT
 * ============================================================================
 *
 * Initialization:
 * - Eager instantiation (@Component, @Service) costs time at startup
 * - Lazy instantiation (@Lazy) defers cost to first use
 * - Heavy init logic should be done in separate thread pool (don't block startup)
 *
 * Destruction:
 * - Called on context.close() (e.g., during app shutdown in Kubernetes graceful termination)
 * - Should be fast; long-running cleanup blocks shutdown (respect terminationGracePeriodSeconds)
 *
 * ============================================================================
 */
@Component
public class BeanLifecycleDemo implements InitializingBean, DisposableBean {
    private static final Logger log = LoggerFactory.getLogger(BeanLifecycleDemo.class);
    private String resourceId;
    private boolean initialized = false;

    /**
     * PHASE 1: Constructor called (instantiation)
     * Dependency injection via constructor happens AFTER this.
     */
    public BeanLifecycleDemo() {
        log.info("[1] CONSTRUCTOR CALLED");
        log.info("    At this point: bean instance created, dependencies NOT yet injected");
    }

    /**
     * PHASE 2: @PostConstruct called after all dependencies are injected
     * Use this for:
     * - Initializing resources
     * - Warming up caches
     * - Starting background threads
     * - Connecting to external systems
     *
     * BEST PRACTICE: Keep this fast; don't block startup with long operations.
     * For slow initialization, use a separate thread pool or ApplicationRunner.
     */
    @PostConstruct
    public void init() {
        log.info("[2] @PostConstruct CALLED - Post-initialization setup");
        log.info("    At this point: all dependencies injected, bean about to be used");
        
        this.resourceId = "resource-" + System.nanoTime();
        this.initialized = true;
        
        log.info("    Resource initialized with ID: {}", resourceId);
        log.info("    Bean now ready for application use");
    }

    /**
     * PHASE 3: InitializingBean.afterPropertiesSet() called after @PostConstruct
     * Equivalent to @PostConstruct but Spring-specific (not portable).
     * If both exist, @PostConstruct is called first.
     *
     * NOTE: Prefer @PostConstruct over this interface in modern code.
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        log.info("[3] afterPropertiesSet() CALLED - InitializingBean interface method");
        log.info("    This is called AFTER @PostConstruct");
        log.info("    Avoid using this; prefer @PostConstruct instead");
    }

    /**
     * PHASE 4: @PreDestroy called when ApplicationContext is closing
     * Use this for:
     * - Closing database connections
     * - Stopping background threads
     * - Releasing file handles
     * - Unregistering from external systems
     *
     * BEST PRACTICE: Must complete quickly; blocking prevents app shutdown.
     * Set terminationGracePeriodSeconds in Kubernetes manifests accordingly.
     */
    @PreDestroy
    public void cleanup() {
        log.info("[4] @PreDestroy CALLED - Pre-destruction cleanup");
        log.info("    At this point: ApplicationContext shutting down");
        
        if (initialized) {
            log.info("    Releasing resource: {}", resourceId);
            this.initialized = false;
        }
        
        log.info("    Cleanup completed");
    }

    /**
     * PHASE 5: DisposableBean.destroy() called after @PreDestroy
     * Equivalent to @PreDestroy but Spring-specific (not portable).
     * If both exist, @PreDestroy is called first.
     *
     * NOTE: Prefer @PreDestroy over this interface in modern code.
     */
    @Override
    public void destroy() throws Exception {
        log.info("[5] destroy() CALLED - DisposableBean interface method");
        log.info("    This is called AFTER @PreDestroy");
        log.info("    Avoid using this; prefer @PreDestroy instead");
    }

    // Getters
    public String getResourceId() {
        return resourceId;
    }

    public boolean isInitialized() {
        return initialized;
    }
}
