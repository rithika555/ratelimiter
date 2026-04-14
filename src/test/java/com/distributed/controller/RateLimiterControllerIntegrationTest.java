package com.distributed.controller;

import com.distributed.RateLimiterCacheApplication;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest(classes = RateLimiterCacheApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class RateLimiterControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

   

    @Test
    @DisplayName("POST /rate-limit → 200 when within limit")
    void testRateLimitAllowed() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("userId", "it-user-allow"));

        mockMvc.perform(post("/rate-limit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.allowed").value(true))
                .andExpect(jsonPath("$.data.userId").value("it-user-allow"));
    }

    @Test
    @DisplayName("POST /rate-limit → 429 after limit exceeded")
    void testRateLimitBlocked() throws Exception {
        
        String userId = "it-user-block";
        String body   = objectMapper.writeValueAsString(Map.of("userId", userId));

        for (int i = 0; i < 10; i++) {
            mockMvc.perform(post("/rate-limit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(post("/rate-limit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.data.allowed").value(false));
    }

    @Test
    @DisplayName("POST /rate-limit → 400 when userId is blank")
    void testRateLimitBlankUserIdReturns400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("userId", ""));

        mockMvc.perform(post("/rate-limit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    @DisplayName("POST /rate-limit → 400 when body is missing")
    void testRateLimitMissingBodyReturns400() throws Exception {
        mockMvc.perform(post("/rate-limit")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    

    @Test
    @DisplayName("GET /rate-limit/status → 200 with current count")
    void testGetStatus() throws Exception {
        mockMvc.perform(get("/rate-limit/status")
                        .param("userId", "it-status-user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isNumber());
    }

    @Test
    @DisplayName("GET /rate-limit/status → 400 when userId param missing")
    void testGetStatusMissingParam() throws Exception {
        mockMvc.perform(get("/rate-limit/status"))
                .andExpect(status().isBadRequest());
    }

    

    @Test
    @DisplayName("DELETE /rate-limit/reset → 200 confirmation")
    void testResetUser() throws Exception {
        mockMvc.perform(delete("/rate-limit/reset")
                        .param("userId", "it-reset-user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    

    @Test
    @DisplayName("GET /rate-limit/stats → 200 with trackedUsers field")
    void testGetStats() throws Exception {
        mockMvc.perform(get("/rate-limit/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.trackedUsers").isNumber());
    }
}