package com.study.assistant.web;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
public class HealthController {
    public record HealthResponse(String status, Instant timestamp) { }
    @GetMapping("/api/health")       // maps GET requests to this path
    public HealthResponse health() {
        return new HealthResponse("UP", Instant.now());
    }
}
