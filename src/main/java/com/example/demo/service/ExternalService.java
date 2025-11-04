package com.example.demo.service;

import com.example.demo.external.ExternalClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Service;

/**
 * Wraps ExternalClient with resilience4j annotations to show retry/circuit-breaker behavior.
 */
@Service
public class ExternalService {
    private final ExternalClient client;
    public ExternalService(ExternalClient client) { this.client = client; }

    @Retry(name = "externalService")
    @CircuitBreaker(name = "default", fallbackMethod = "fallback")
    public String call() {
        return client.call();
    }

    public String fallback(Throwable t) {
        return "fallback-result";
    }
}
