package com.ecommerce.platform.adapter.in.web;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Simple liveness / readiness probe endpoint.
 *
 * <p>Returns a JSON object indicating that the service is running. This
 * endpoint is intentionally kept outside the versioned {@code /api/v1} prefix
 * so that infrastructure tooling (load balancers, Kubernetes probes, etc.) can
 * reach it without authentication.
 *
 * <pre>
 * GET /health
 * 200 OK
 * {"status":"UP","service":"ecommerce-platform"}
 * </pre>
 */
@RestController
public class HealthController {

    private static final Map<String, String> HEALTH_RESPONSE =
            Map.of("status", "UP", "service", "ecommerce-platform");

    /**
     * Returns the service health status.
     *
     * @return a map serialised to {@code {"status":"UP","service":"ecommerce-platform"}}
     */
    @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, String> health() {
        return HEALTH_RESPONSE;
    }
}
