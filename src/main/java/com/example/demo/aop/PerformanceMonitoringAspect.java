package com.example.demo.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * ============================================================================
 * ADVANCED AOP PATTERNS with ProceedingJoinPoint (PJP)
 * ============================================================================
 *
 * AOP TERMINOLOGY:
 * - Join Point: Specific point in program execution (method call, field access, exception)
 * - Pointcut: Expression selecting join points (e.g., execution(* com.example.demo.service.*.*(..)))
 * - Advice: Code run at join point (@Before, @After, @Around, @AfterReturning, @AfterThrowing)
 * - Aspect: Modularization of cross-cutting concern (e.g., logging, security, performance monitoring)
 * - Weaving: Process of applying aspect to target code (compile-time, load-time, or runtime)
 *
 * POINTCUT EXPRESSIONS:
 * - execution(*...): Matches method execution join points
 * - call(...): Matches method call join points
 * - within(...): Methods inside specific class/package
 * - @annotation(...): Methods annotated with @CustomAnnotation
 * - args(...): Methods taking specific argument types
 * - target(...): Methods on classes implementing interface
 * - this(...): Join points where proxy is instance of type
 *
 * ============================================================================
 * ADVICE TYPES
 * ============================================================================
 *
 * @Before: Execute before join point
 *   - Cannot see return value
 *   - Cannot prevent execution
 *   - USE: Logging parameters, security checks, preconditions
 *
 * @After: Execute after join point (always, like finally)
 *   - Cannot see return value or exception
 *   - USE: Cleanup, resource release
 *
 * @AfterReturning: Execute after successful return
 *   - Can see return value
 *   - Cannot see exceptions
 *   - USE: Post-process results, cache population
 *
 * @AfterThrowing: Execute after exception
 *   - Can see exception
 *   - USE: Error logging, recovery logic
 *
 * @Around (ProceedingJoinPoint): Full control over execution
 *   - Can see everything: parameters, return value, exception
 *   - Can prevent execution (don't call proceed())
 *   - Can modify arguments or return value
 *   - Can wrap with try-catch
 *   - USE: Performance monitoring, caching, transaction management
 *
 * ============================================================================
 * PROCEEDINGJOINPOINT (PJP) - The Most Powerful Advice Type
 * ============================================================================
 *
 * pjp.proceed() — Invoke actual target method
 * pjp.getArgs() — Get method arguments array
 * pjp.getSignature() — Method metadata (name, parameters, return type)
 * pjp.getTarget() — The object instance (bean)
 * pjp.getThis() — The proxy instance
 * pjp.getStaticPart() — Static part of join point
 *
 * ============================================================================
 * INTERVIEW QUESTIONS & ANSWERS
 * ============================================================================
 *
 * Q1: What's the difference between @Around and @Before/@After?
 * A: @Around wraps method (full control over execution, parameters, return value)
 *    @Before/@After execute before/after (less control, can't modify)
 *    @Around is more powerful but has overhead; use when you need full control.
 *
 * Q2: How does Spring implement AOP?
 * A: JDK Dynamic Proxy (if bean implements interface) or CGLIB Proxy (for classes).
 *    Spring creates proxy object wrapping real bean; proxy intercepts calls.
 *    Real method is in proxy.proceed() call.
 *
 * Q3: What are AOP limitations?
 * A: - Only applies to Spring beans (not POJO created with new)
 *    - Self-invocation bypasses proxy (bean calling own method from same bean)
 *    - Private methods not intercepted (proxy wraps public interface)
 *    - Performance overhead of proxy creation and method interception
 *
 * Q4: When should I use AOP?
 * A: Cross-cutting concerns that span multiple classes:
 *    - Logging and tracing
 *    - Performance monitoring
 *    - Security checks
 *    - Caching
 *    - Transaction management
 *    DON'T use AOP for business logic (use service layer instead)
 *
 * Q5: What's runtime weaving in Spring AOP?
 * A: Spring uses runtime weaving (via proxy). Creates proxy at bean instantiation.
 *    NOT compile-time or load-time weaving (which is AspectJ's approach).
 *
 * Q6: How does exception handling work in @Around?
 * A: If target method throws exception, it propagates from pjp.proceed().
 *    Use try-catch to handle, log, transform, or suppress exceptions.
 *
 * Q7: Can I access method annotations in @Around?
 * A: Yes: ((MethodSignature)pjp.getSignature()).getMethod()
 *    .getAnnotation(YourAnnotation.class)
 *
 * ============================================================================
 * PERFORMANCE CONSIDERATIONS
 * ============================================================================
 *
 * - Proxy creation: Minimal overhead (once per bean creation)
 * - Method interception: ~1-5% overhead per intercepted call (depends on aspect logic)
 * - Reflection in getSignature(), getArgs(): Negligible (cached by JVM)
 * - Complex aspectbindings: Can accumulate if multiple aspects on same method
 *
 * Optimization:
 * - Use pointcut with wildcards carefully (can match too many methods)
 * - Keep aspect logic fast (minimal processing)
 * - Avoid reflection where possible
 * - Profile with JFR (Java Flight Recorder) to measure impact
 *
 * ============================================================================
 */
@Aspect
@Component
public class PerformanceMonitoringAspect {
    private static final Logger log = LoggerFactory.getLogger(PerformanceMonitoringAspect.class);

    /**
     * ========================================================================
     * @AROUND ADVICE - Full control over method execution
     * ========================================================================
     * 
     * Pointcut: execution(* com.example.demo.service.*.*(..))
     * - *: Return type (any)
     * - com.example.demo.service.*: Class pattern (any class in service package)
     * - .*: Method name pattern (any method)
     * - (..): Parameters pattern (any number of parameters)
     *
     * This aspect monitors performance of all service methods:
     * - Logs method entry with parameters
     * - Measures execution time
     * - Logs result or exception
     * - Issues warning if execution exceeds 1000ms
     */
    @Around("execution(* com.example.demo.service.*.*(..))")
    public Object monitorPerformance(ProceedingJoinPoint pjp) throws Throwable {
        // Extract method signature
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        String methodName = signature.getName();
        String className = pjp.getTarget().getClass().getSimpleName();
        Object[] args = pjp.getArgs();
        String[] paramNames = signature.getParameterNames();

        // Log entry
        long startTime = System.currentTimeMillis();
        log.debug(">>> [SERVICE CALL START] {}.{}()", className, methodName);
        if (args.length > 0) {
            StringBuilder sb = new StringBuilder("    Args: ");
            for (int i = 0; i < args.length; i++) {
                sb.append(paramNames[i]).append("=").append(args[i]);
                if (i < args.length - 1) sb.append(", ");
            }
            log.debug(sb.toString());
        }

        try {
            // Invoke actual method
            Object result = pjp.proceed();
            
            long duration = System.currentTimeMillis() - startTime;
            String resultStr = result != null ? result.getClass().getSimpleName() : "void";
            
            // Log result
            if (duration > 1000) {
                // Warn on slow execution
                log.warn("<<< [SERVICE CALL SLOW] {}.{} returned {} in {} ms", 
                        className, methodName, resultStr, duration);
            } else {
                log.debug("<<< [SERVICE CALL SUCCESS] {}.{} returned {} in {} ms", 
                        className, methodName, resultStr, duration);
            }
            
            return result;
        } catch (Throwable ex) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("<<< [SERVICE CALL ERROR] {}.{} threw {} after {} ms: {}", 
                    className, methodName, ex.getClass().getSimpleName(), duration, ex.getMessage());
            throw ex; // Re-throw for caller to handle
        }
    }

    /**
     * ========================================================================
     * @BEFORE ADVICE - Execute before method execution
     * ========================================================================
     * 
     * Pointcut: execution(public * com.example.demo.controller.*.*(..)) && @annotation(org.springframework.web.bind.annotation.PostMapping)
     * Triggers before all @PostMapping annotated methods in controllers
     *
     * NOTE: @annotation matching requires enabling specific annotation detection
     */
    @Before("execution(public * com.example.demo.controller.*.*(..))")
    public void beforeControllerCall() {
        log.debug(">>> [CONTROLLER] Before request handling");
    }

    /**
     * ========================================================================
     * @AFTERRETURNING ADVICE - Execute after successful method return
     * ========================================================================
     * 
     * Pointcut: execution(* com.example.demo.repo.*.*(..))
     * Parameter: returning = "result" binds return value
     *
     * Useful for: Post-processing results, result validation, result caching
     */
    @AfterReturning(
        pointcut = "execution(* com.example.demo.repo.*.*(..))",
        returning = "result"
    )
    public void afterRepoCall(JoinPoint jp, Object result) {
        String resultType = result != null ? result.getClass().getSimpleName() : "null";
        log.debug("<<< [REPOSITORY] Method {} returned type: {}", 
                jp.getSignature().getName(), resultType);
    }

    /**
     * ========================================================================
     * @AFTERTHROWING ADVICE - Execute when method throws exception
     * ========================================================================
     * 
     * Pointcut: execution(* com.example.demo.service.*.*(..))
     * Parameter: throwing = "ex" binds thrown exception
     *
     * Useful for: Exception logging, error metrics, error recovery
     */
    @AfterThrowing(
        pointcut = "execution(* com.example.demo.service.*.*(..))",
        throwing = "ex"
    )
    public void afterServiceThrows(JoinPoint jp, Exception ex) {
        String methodName = jp.getSignature().getName();
        log.error("<<< [SERVICE ERROR] {} threw {}: {}", 
                methodName, ex.getClass().getSimpleName(), ex.getMessage());
    }

    /**
     * ========================================================================
     * @AFTER ADVICE - Execute after method (always, like finally)
     * ========================================================================
     * 
     * Pointcut: execution(* com.example.demo.external.*.*(..))
     *
     * Useful for: Resource cleanup, logging completion, statistics
     */
    @After("execution(* com.example.demo.external.*.*(..))")
    public void afterExternalCall(JoinPoint jp) {
        log.debug("<<< [EXTERNAL] Call to {} completed (cleanup if needed)", 
                jp.getSignature().getName());
    }
}
