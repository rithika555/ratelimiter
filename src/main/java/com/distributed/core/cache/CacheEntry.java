package com.distributed.core.cache;

import java.time.Instant;


public final class CacheEntry {

    private final Object value;
    private final long expiryEpochMs;

    
    public CacheEntry(Object value, long expiryEpochMs) {
        this.value        = value;
        this.expiryEpochMs = expiryEpochMs;
    }

    
    public Object getValue() {
        return value;
    }

    
    public long getExpiryEpochMs() {
        return expiryEpochMs;
    }

    
    public boolean isExpired() {
        return Instant.now().toEpochMilli() >= expiryEpochMs;
    }

    
    public long remainingTtlMs() {
        return expiryEpochMs - Instant.now().toEpochMilli();
    }

    @Override
    public String toString() {
        return "CacheEntry{value=" + value
                + ", expiryEpochMs=" + expiryEpochMs
                + ", expired=" + isExpired() + "}";
    }
}