package com.distributed.service;

import com.distributed.core.cache.LRUCacheStore;
import com.distributed.model.request.CachePutRequest;
import com.distributed.model.response.CacheGetResponse;
import com.distributed.model.response.CachePutResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheService.class);

    private final LRUCacheStore cacheStore;

    public CacheService(LRUCacheStore cacheStore) {
        this.cacheStore = cacheStore;
    }

    
    public CachePutResponse put(CachePutRequest request) {
        log.debug("Cache PUT key='{}' ttl={}s", request.getKey(), request.getTtlSeconds());

        if (request.getTtlSeconds() != null && request.getTtlSeconds() > 0) {
            cacheStore.put(request.getKey(), request.getValue(), request.getTtlSeconds());
        } else {
            cacheStore.put(request.getKey(), request.getValue());
        }

        log.info("Cache PUT success: key='{}'", request.getKey());

        return CachePutResponse.builder()
                .key(request.getKey())
                .success(true)
                .message("Entry stored successfully")
                .currentCacheSize(cacheStore.size())
                .build();
    }

    
    public CacheGetResponse get(String key) {
        log.debug("Cache GET key='{}'", key);

        Optional<Object> result = cacheStore.get(key);

        if (result.isPresent()) {
            log.info("Cache HIT: key='{}'", key);
            return CacheGetResponse.builder()
                    .key(key)
                    .value(result.get())
                    .hit(true)
                    .message("Cache hit")
                    .build();
        } else {
            log.info("Cache MISS: key='{}'", key);
            return CacheGetResponse.builder()
                    .key(key)
                    .value(null)
                    .hit(false)
                    .message("Cache miss: key not found or expired")
                    .build();
        }
    }

    
    public boolean delete(String key) {
        boolean removed = cacheStore.delete(key);
        log.info("Cache DELETE key='{}' removed={}", key, removed);
        return removed;
    }

    
    public int size() {
        return cacheStore.size();
    }

    
    public void clear() {
        cacheStore.clear();
        log.warn("Cache cleared by service call");
    }

    
    public int evictExpired() {
        int evicted = cacheStore.evictExpired();
        log.info("Manual eviction triggered: {} entries removed", evicted);
        return evicted;
    }
}