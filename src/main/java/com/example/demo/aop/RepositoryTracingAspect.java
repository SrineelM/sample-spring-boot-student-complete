package com.example.demo.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Aspect that logs execution time of repository methods.
 * Useful to trace slow DB calls during development and testing.
 */
@Aspect
@Component
public class RepositoryTracingAspect {
    private static final Logger log = LoggerFactory.getLogger(RepositoryTracingAspect.class);

    @Around("execution(* com.example.demo.repo.*.*(..))")
    public Object traceRepository(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return pjp.proceed();
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            log.info("[RepositoryTracing] {} executed in {} ms", pjp.getSignature(), elapsed);
        }
    }
}
