package com.distributed.controller;

import com.distributed.model.request.CachePutRequest;
import com.distributed.model.response.ApiResponse;
import com.distributed.model.response.CacheGetResponse;
import com.distributed.model.response.CachePutResponse;
import com.distributed.service.CacheService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;


@RestController
@RequestMapping("/cache")
@Validated
public class CacheController {

    private static final Logger log = LoggerFactory.getLogger(CacheController.class);

    private final CacheService cacheService;

    public CacheController(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    
    @PostMapping("/put")
    public ResponseEntity<ApiResponse<CachePutResponse>> put(
            @Valid @RequestBody CachePutRequest request) {

        log.debug("POST /cache/put → key='{}' ttl={}s", request.getKey(), request.getTtlSeconds());

        CachePutResponse result = cacheService.put(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok(result, HttpStatus.CREATED.value()));
    }

    
    @GetMapping("/get")
    public ResponseEntity<ApiResponse<CacheGetResponse>> get(
            @RequestParam @NotBlank(message = "key query param must not be blank") String key) {

        log.debug("GET /cache/get → key='{}'", key);

        CacheGetResponse result = cacheService.get(key);

        if (result.isHit()) {
            return ResponseEntity.ok(ApiResponse.ok(result));
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.ok(result, HttpStatus.NOT_FOUND.value()));
        }
    }

    
    @DeleteMapping("/delete")
    public ResponseEntity<ApiResponse<String>> delete(
            @RequestParam @NotBlank(message = "key query param must not be blank") String key) {

        log.info("DELETE /cache/delete → key='{}'", key);

        boolean removed = cacheService.delete(key);
        if (removed) {
            return ResponseEntity.ok(ApiResponse.ok("Key '" + key + "' deleted successfully"));
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Key '" + key + "' not found in cache", HttpStatus.NOT_FOUND.value()));
        }
    }

    
    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse<String>> clear() {
        log.warn("DELETE /cache/clear — full cache wipe requested");
        cacheService.clear();
        return ResponseEntity.ok(ApiResponse.ok("Cache cleared successfully"));
    }

    
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> stats() {
        log.debug("GET /cache/stats");
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("currentSize", cacheService.size());
        return ResponseEntity.ok(ApiResponse.ok(stats));
    }

    
    @PostMapping("/evict-expired")
    public ResponseEntity<ApiResponse<Map<String, Object>>> evictExpired() {
        log.info("POST /cache/evict-expired — manual sweep triggered");
        int evicted = cacheService.evictExpired();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("evictedEntries", evicted);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}