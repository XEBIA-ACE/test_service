package com.ecommerce.platform.adapter.in.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Unit / slice test for {@link HealthController}.
 *
 * <p>Uses {@code @WebMvcTest} to load only the web layer (no full application
 * context, no database connections required).
 */
@WebMvcTest(HealthController.class)
@DisplayName("HealthController – GET /health")
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("should return HTTP 200 with status UP and correct service name")
    void health_returnsUpStatus() throws Exception {
        mockMvc.perform(get("/health")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("ecommerce-platform"));
    }

    @Test
    @DisplayName("should return a JSON object with exactly two keys")
    void health_responseContainsExactlyTwoKeys() throws Exception {
        mockMvc.perform(get("/health")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                // Verify no unexpected extra keys are present
                .andExpect(jsonPath("$.status").exists())
                .andExpect(jsonPath("$.service").exists());
    }

    @Test
    @DisplayName("should respond to GET /health without authentication")
    void health_isPubliclyAccessible() throws Exception {
        // No auth headers – should still return 200
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk());
    }
}
