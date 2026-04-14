package com.distributed.service;

import com.distributed.core.ratelimiter.SlidingWindowRateLimiter;
import com.distributed.model.request.RateLimitRequest;
import com.distributed.model.response.RateLimitResponse;
import com.distributed.util.TimeUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;


@Service
public class RateLimiterService {

    private static final Logger log = LoggerFactory.getLogger(RateLimiterService.class);

    private final SlidingWindowRateLimiter rateLimiter;

    public RateLimiterService(SlidingWindowRateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    
    public RateLimitResponse checkRateLimit(RateLimitRequest request) {
        log.debug("Rate-limit check for userId='{}'", request.getUserId());

        boolean allowed = rateLimiter.isAllowed(request.getUserId());
        int currentCount = rateLimiter.getCurrentCount(request.getUserId());

        
        int maxRequests = getMaxRequests();
        int remaining   = Math.max(0, maxRequests - currentCount);

        RateLimitResponse response = RateLimitResponse.builder()
                .userId(request.getUserId())
                .allowed(allowed)
                .limit(maxRequests)
                .remaining(remaining)
                .windowResetAt(TimeUtil.nowPlusSeconds(getWindowSizeSeconds()))
                .message(allowed ? "Request allowed" : "Rate limit exceeded. Try again later.")
                .build();

        log.info("Rate-limit decision: userId='{}' allowed={} remaining={}/{}",
                request.getUserId(), allowed, remaining, maxRequests);

        return response;
    }

    
    public int getCurrentCount(String userId) {
        return rateLimiter.getCurrentCount(userId);
    }

    
    public void resetUser(String userId) {
        rateLimiter.resetUser(userId);
        log.info("Rate-limit state reset for userId='{}'", userId);
    }

    
    public int getTrackedUserCount() {
        return rateLimiter.getTrackedUserCount();
    }

    

    
    private int getMaxRequests() {
        
        return rateLimiter.getMaxRequests();
    }

    private int getWindowSizeSeconds() {
        return rateLimiter.getWindowSizeSeconds();
    }
}