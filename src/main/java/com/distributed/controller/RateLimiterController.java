package com.distributed.controller;

import com.distributed.model.request.RateLimitRequest;
import com.distributed.model.response.ApiResponse;
import com.distributed.model.response.RateLimitResponse;
import com.distributed.service.RateLimiterService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/rate-limit")
@Validated
public class RateLimiterController {

    private static final Logger log = LoggerFactory.getLogger(RateLimiterController.class);

    private final RateLimiterService rateLimiterService;

    public RateLimiterController(RateLimiterService rateLimiterService) {
        this.rateLimiterService = rateLimiterService;
    }

    
    @PostMapping
    public ResponseEntity<ApiResponse<RateLimitResponse>> checkRateLimit(
            @Valid @RequestBody RateLimitRequest request) {

        log.debug("POST /rate-limit → userId='{}'", request.getUserId());

        RateLimitResponse result = rateLimiterService.checkRateLimit(request);

        if (result.isAllowed()) {
            return ResponseEntity
                    .ok(ApiResponse.ok(result));
        } else {
            
            return ResponseEntity
                    .status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(ApiResponse.ok(result, HttpStatus.TOO_MANY_REQUESTS.value()));
        }
    }

    
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Integer>> getUserStatus(
            @RequestParam @NotBlank(message = "userId query param must not be blank") String userId) {

        log.debug("GET /rate-limit/status → userId='{}'", userId);
        int count = rateLimiterService.getCurrentCount(userId);
        return ResponseEntity.ok(ApiResponse.ok(count));
    }

    
    @DeleteMapping("/reset")
    public ResponseEntity<ApiResponse<String>> resetUser(
            @RequestParam @NotBlank(message = "userId query param must not be blank") String userId) {

        log.info("DELETE /rate-limit/reset → userId='{}'", userId);
        rateLimiterService.resetUser(userId);
        return ResponseEntity.ok(ApiResponse.ok("Rate-limit state reset for userId: " + userId));
    }

    
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Object>> getStats() {
        log.debug("GET /rate-limit/stats");
        int trackedUsers = rateLimiterService.getTrackedUserCount();

        var stats = new java.util.LinkedHashMap<String, Object>();
        stats.put("trackedUsers", trackedUsers);

        return ResponseEntity.ok(ApiResponse.ok(stats));
    }
}