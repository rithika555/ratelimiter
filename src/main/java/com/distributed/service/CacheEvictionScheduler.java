package com.distributed.service;

import com.distributed.config.CacheProperties;
import com.distributed.core.cache.LRUCacheStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


@Component
public class CacheEvictionScheduler {

    private static final Logger log = LoggerFactory.getLogger(CacheEvictionScheduler.class);

    private final LRUCacheStore cacheStore;
    private final CacheProperties cacheProperties;

    public CacheEvictionScheduler(LRUCacheStore cacheStore, CacheProperties cacheProperties) {
        this.cacheStore       = cacheStore;
        this.cacheProperties  = cacheProperties;
    }

    
    @Scheduled(fixedDelayString = "#{${cache.eviction-interval-seconds:30} * 1000}")
    public void evictExpiredEntries() {
        log.debug("Running scheduled cache eviction sweep...");
        int evicted = cacheStore.evictExpired();
        if (evicted > 0) {
            log.info("Scheduled eviction removed {} expired entries", evicted);
        } else {
            log.debug("Scheduled eviction found 0 expired entries");
        }
    }
}