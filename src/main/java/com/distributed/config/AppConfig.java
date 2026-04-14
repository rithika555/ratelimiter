package com.distributed.config;

import com.distributed.core.cache.LRUCacheStore;
import com.distributed.core.ratelimiter.SlidingWindowRateLimiter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;


@Configuration
public class AppConfig {

    
    @Bean
    public SlidingWindowRateLimiter slidingWindowRateLimiter(RateLimiterProperties props) {
        return new SlidingWindowRateLimiter(
                props.getMaxRequests(),
                props.getWindowSizeSeconds(),
                props.getMaxTrackedUsers()
        );
    }

    
    @Bean
    public LRUCacheStore lruCacheStore(CacheProperties props) {
        return new LRUCacheStore(props.getMaxSize(), props.getDefaultTtlSeconds());
    }

    
    @Bean(destroyMethod = "shutdown")
    public ScheduledExecutorService evictionExecutor() {
        return Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "cache-eviction-thread");
            thread.setDaemon(true);
            return thread;
        });
    }
}