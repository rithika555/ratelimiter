package com.distributed;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class RateLimiterCacheApplication {

    public static void main(String[] args) {
        SpringApplication.run(RateLimiterCacheApplication.class, args);
    }
}