package com.distributed.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;


@Configuration
@ConfigurationProperties(prefix = "cache")
@Validated
public class CacheProperties {

    @Min(value = 1, message = "max-size must be at least 1")
    private int maxSize = 1000;

    
    @Min(value = 1, message = "default-ttl-seconds must be at least 1")
    private long defaultTtlSeconds = 300;

    
    @Min(value = 1, message = "eviction-interval-seconds must be at least 1")
    private long evictionIntervalSeconds = 30;

    
    public int getMaxSize() {
        return maxSize;
    }

    public void setMaxSize(int maxSize) {
        this.maxSize = maxSize;
    }

    public long getDefaultTtlSeconds() {
        return defaultTtlSeconds;
    }

    public void setDefaultTtlSeconds(long defaultTtlSeconds) {
        this.defaultTtlSeconds = defaultTtlSeconds;
    }

    public long getEvictionIntervalSeconds() {
        return evictionIntervalSeconds;
    }

    public void setEvictionIntervalSeconds(long evictionIntervalSeconds) {
        this.evictionIntervalSeconds = evictionIntervalSeconds;
    }
}