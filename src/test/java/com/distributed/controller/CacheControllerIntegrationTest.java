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
class CacheControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    

    @Test
    @DisplayName("POST /cache/put → 201 with success flag")
    void testPutEntry() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("key", "greeting", "value", "hello-world", "ttlSeconds", 60));

        mockMvc.perform(post("/cache/put")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.success").value(true))
                .andExpect(jsonPath("$.data.key").value("greeting"));
    }

    @Test
    @DisplayName("POST /cache/put → 201 without ttlSeconds (uses default)")
    void testPutEntryWithoutTtl() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("key", "no-ttl-key", "value", 42));

        mockMvc.perform(post("/cache/put")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.success").value(true));
    }

    @Test
    @DisplayName("POST /cache/put → 400 when key is blank")
    void testPutBlankKeyReturns400() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("key", "", "value", "v"));

        mockMvc.perform(post("/cache/put")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    @DisplayName("POST /cache/put → 400 when value is absent")
    void testPutMissingValueReturns400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of("key", "some-key"));

        mockMvc.perform(post("/cache/put")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    

    @Test
    @DisplayName("GET /cache/get → 200 with hit=true for existing key")
    void testGetExistingKey() throws Exception {
        
        String putBody = objectMapper.writeValueAsString(
                Map.of("key", "it-cache-key", "value", "it-cache-value", "ttlSeconds", 60));
        mockMvc.perform(post("/cache/put")
                .contentType(MediaType.APPLICATION_JSON)
                .content(putBody));

        
        mockMvc.perform(get("/cache/get").param("key", "it-cache-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.hit").value(true))
                .andExpect(jsonPath("$.data.value").value("it-cache-value"));
    }

    @Test
    @DisplayName("GET /cache/get → 404 with hit=false for missing key")
    void testGetMissingKey() throws Exception {
        mockMvc.perform(get("/cache/get").param("key", "definitely-not-here"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.data.hit").value(false));
    }

    @Test
    @DisplayName("GET /cache/get → 400 when key param missing")
    void testGetMissingParam() throws Exception {
        mockMvc.perform(get("/cache/get"))
                .andExpect(status().isBadRequest());
    }

    
    @Test
    @DisplayName("DELETE /cache/delete → 200 for existing key")
    void testDeleteExistingKey() throws Exception {
        
        String putBody = objectMapper.writeValueAsString(
                Map.of("key", "del-key", "value", "del-value", "ttlSeconds", 60));
        mockMvc.perform(post("/cache/put")
                .contentType(MediaType.APPLICATION_JSON)
                .content(putBody));

        mockMvc.perform(delete("/cache/delete").param("key", "del-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("DELETE /cache/delete → 404 for missing key")
    void testDeleteMissingKey() throws Exception {
        mockMvc.perform(delete("/cache/delete").param("key", "ghost-key"))
                .andExpect(status().isNotFound());
    }

    

    @Test
    @DisplayName("GET /cache/stats → 200 with currentSize field")
    void testCacheStats() throws Exception {
        mockMvc.perform(get("/cache/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.currentSize").isNumber());
    }

    

    @Test
    @DisplayName("POST /cache/evict-expired → 200 with evictedEntries count")
    void testEvictExpired() throws Exception {
        mockMvc.perform(post("/cache/evict-expired"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.evictedEntries").isNumber());
    }

    

    @Test
    @DisplayName("DELETE /cache/clear → 200 confirmation")
    void testClear() throws Exception {
        mockMvc.perform(delete("/cache/clear"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}