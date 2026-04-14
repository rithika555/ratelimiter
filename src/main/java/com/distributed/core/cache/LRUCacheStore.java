package com.distributed.core.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;


public class LRUCacheStore {

    private static final Logger log = LoggerFactory.getLogger(LRUCacheStore.class);

    private final int maxSize;
    private final long defaultTtlSeconds;
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    
    private final LinkedHashMap<String, CacheEntry> store;

    ic LRUCacheStore(int maxSize, long defaultTtlSeconds) {
        this.maxSize           = maxSize;
        this.defaultTtlSeconds = defaultTtlSeconds;

        // loadFactor 0.75, accessOrder=true → enables LRU ordering
        this.store = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, CacheEntry> eldest) {
                boolean shouldRemove = size() > maxSize;
                if (shouldRemove) {
                    log.debug("LRU eviction triggered: removing eldest key='{}'", eldest.getKey());
                }
                return shouldRemove;
            }
        };

        log.info("LRUCacheStore initialised: maxSize={}, defaultTtlSeconds={}", maxSize, defaultTtlSeconds);
    }

    
    public void put(String key, Object value) {
        put(key, value, defaultTtlSeconds);
    }

    
    public void put(String key, Object value, long ttlSeconds) {
        validateKey(key);
        if (ttlSeconds <= 0) {
            throw new IllegalArgumentException("ttlSeconds must be positive, got: " + ttlSeconds);
        }

        long expiryEpochMs = Instant.now().toEpochMilli() + (ttlSeconds * 1_000);
        CacheEntry entry = new CacheEntry(value, expiryEpochMs);

        lock.writeLock().lock();
        try {
            store.put(key, entry);
            log.debug("PUT key='{}' ttlSeconds={} expiresAt={}", key, ttlSeconds, expiryEpochMs);
        } finally {
            lock.writeLock().unlock();
        }
    }

    
    public Optional<Object> get(String key) {
        validateKey(key);

        
        lock.readLock().lock();
        CacheEntry entry;
        try {
            entry = store.get(key);
        } finally {
            lock.readLock().unlock();
        }

        if (entry == null) {
            log.debug("GET key='{}' → MISS (not found)", key);
            return Optional.empty();
        }

        if (entry.isExpired()) {
            
            lock.writeLock().lock();
            try {
                
                CacheEntry recheck = store.get(key);
                if (recheck != null && recheck.isExpired()) {
                    store.remove(key);
                    log.debug("GET key='{}' → MISS (expired, removed)", key);
                }
            } finally {
                lock.writeLock().unlock();
            }
            return Optional.empty();
        }

        log.debug("GET key='{}' → HIT", key);
        return Optional.of(entry.getValue());
    }

    
    public boolean delete(String key) {
        validateKey(key);
        lock.writeLock().lock();
        try {
            boolean removed = store.remove(key) != null;
            log.debug("DELETE key='{}' → removed={}", key, removed);
            return removed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    
    public boolean containsKey(String key) {
        return get(key).isPresent();
    }

    
    public void clear() {
        lock.writeLock().lock();
        try {
            store.clear();
            log.info("Cache cleared");
        } finally {
            lock.writeLock().unlock();
        }
    }

    
    public int size() {
        lock.readLock().lock();
        try {
            return store.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    
    public int evictExpired() {
        lock.writeLock().lock();
        try {
            List<String> expired = new ArrayList<>();
            for (Map.Entry<String, CacheEntry> e : store.entrySet()) {
                if (e.getValue().isExpired()) {
                    expired.add(e.getKey());
                }
            }
            expired.forEach(store::remove);
            if (!expired.isEmpty()) {
                log.info("Evicted {} expired cache entries", expired.size());
            }
            return expired.size();
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void validateKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Cache key must not be null or blank");
        }
    }
}