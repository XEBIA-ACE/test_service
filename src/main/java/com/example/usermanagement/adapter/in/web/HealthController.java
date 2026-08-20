package com.example.usermanagement.adapter.in.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Inbound REST adapter — service health check endpoint.
 *
 * <p>GET /api/v1/health returns {@code {"status":"UP"}} with HTTP 200.
 */
@RestController
@RequestMapping("/api/v1")
public class HealthController {

    /**
     * Returns the liveness status of the service.
     *
     * @return 200 OK with {@code {"status":"UP"}}
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
