package com.example.demo.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.LocalTime;

/**
 * Simple reactive endpoint that streams server-sent events (SSE).
 * Good to demonstrate WebFlux alongside classic MVC.
 */
@RestController
public class ReactiveController {

    @GetMapping(value = "/reactive/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamTime() {
        return Flux.interval(Duration.ofSeconds(1))
                .map(i -> "tick: " + LocalTime.now().toString())
                .take(10);
    }
}
