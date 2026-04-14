package com.distributed.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;


@Configuration
@ConfigurationProperties(prefix = "rate.limiter")
@Validated
public class RateLimiterProperties {

    
    @Min(value = 1, message = "max-requests must be at least 1")
    private int maxRequests = 10;

    
    @Min(value = 1, message = "window-size-seconds must be at least 1")
    private int windowSizeSeconds = 60;

    
    @Min(value = 1, message = "max-tracked-users must be at least 1")
    private int maxTrackedUsers = 100000;

    

    public int getMaxRequests() {
        return maxRequests;
    }

    public void setMaxRequests(int maxRequests) {
        this.maxRequests = maxRequests;
    }

    public int getWindowSizeSeconds() {
        return windowSizeSeconds;
    }

    public void setWindowSizeSeconds(int windowSizeSeconds) {
        this.windowSizeSeconds = windowSizeSeconds;
    }

    public int getMaxTrackedUsers() {
        return maxTrackedUsers;
    }

    public void setMaxTrackedUsers(int maxTrackedUsers) {
        this.maxTrackedUsers = maxTrackedUsers;
    }
}