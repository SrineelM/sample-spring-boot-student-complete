package com.example.demo.external;

import org.springframework.stereotype.Component;

/**
 * Simulated external client that sometimes fails.
 * Replace with real HTTP client (WebClient/RestTemplate) in real apps.
 */
@Component
public class ExternalClient {
    public String call() {
        if (Math.random() < 0.5) throw new RuntimeException("external failure (simulated)"); 
        return "external-result";
    }
}
