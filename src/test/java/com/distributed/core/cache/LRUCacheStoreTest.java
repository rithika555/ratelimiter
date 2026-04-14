package com.distributed.core.cache;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;


class LRUCacheStoreTest {

    private LRUCacheStore cache;

    @BeforeEach
    void setUp() {
        
        cache = new LRUCacheStore(5, 60);
    }

    

    @Test
    @DisplayName("put and get should store and retrieve a value")
    void testPutAndGet() {
        cache.put("key1", "value1");
        Optional<Object> result = cache.get("key1");
        assertTrue(result.isPresent(), "Value should be present");
        assertEquals("value1", result.get());
    }

    @Test
    @DisplayName("get on missing key should return empty Optional")
    void testGetMissingKey() {
        Optional<Object> result = cache.get("nonexistent");
        assertFalse(result.isPresent(), "Missing key should return empty Optional");
    }

    @Test
    @DisplayName("delete should remove the key")
    void testDelete() {
        cache.put("key2", "value2");
        assertTrue(cache.delete("key2"), "delete should return true for existing key");
        assertFalse(cache.get("key2").isPresent(), "Key should be gone after delete");
    }

    @Test
    @DisplayName("delete on missing key should return false")
    void testDeleteMissingKey() {
        assertFalse(cache.delete("ghost"), "delete on absent key should return false");
    }

    @Test
    @DisplayName("containsKey should return true for live entry")
    void testContainsKey() {
        cache.put("k3", "v3");
        assertTrue(cache.containsKey("k3"));
    }

    @Test
    @DisplayName("size should reflect number of entries")
    void testSize() {
        assertEquals(0, cache.size());
        cache.put("a", 1);
        cache.put("b", 2);
        assertEquals(2, cache.size());
    }

    @Test
    @DisplayName("clear should remove all entries")
    void testClear() {
        cache.put("x", "1");
        cache.put("y", "2");
        cache.clear();
        assertEquals(0, cache.size());
    }

    

    @Test
    @DisplayName("Entry should be unavailable after TTL expires")
    void testTtlExpiry() throws InterruptedException {
        cache.put("ttl-key", "ttl-value", 1);  // 1-second TTL
        assertTrue(cache.get("ttl-key").isPresent(), "Should be present before expiry");
        Thread.sleep(1200);  // wait > 1 s
        assertFalse(cache.get("ttl-key").isPresent(), "Should be absent after expiry");
    }

    @Test
    @DisplayName("Explicit TTL should override default TTL")
    void testExplicitTtlOverridesDefault() throws InterruptedException {
       
        cache.put("override-key", "val", 1);
        Thread.sleep(1200);
        assertFalse(cache.get("override-key").isPresent(), "Should be expired with explicit 1 s TTL");
    }

    @Test
    @DisplayName("evictExpired should remove all expired entries")
    void testEvictExpired() throws InterruptedException {
        cache.put("exp1", "v1", 1);
        cache.put("exp2", "v2", 1);
        cache.put("live", "v3", 60);
        Thread.sleep(1200);
        int evicted = cache.evictExpired();
        assertEquals(2, evicted, "Two expired entries should be removed");
        assertTrue(cache.get("live").isPresent(), "Live entry should remain");
    }

    

    @Test
    @DisplayName("LRU entry should be evicted when capacity is exceeded")
    void testLruEviction() {
        
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        cache.put("d", 4);
        cache.put("e", 5);
        
        cache.get("a");
        
        cache.put("f", 6);  
        assertFalse(cache.get("b").isPresent(), "'b' should have been LRU-evicted");
        assertTrue(cache.get("a").isPresent(), "'a' was recently accessed, should remain");
    }

    

    @Test
    @DisplayName("Null key on put should throw IllegalArgumentException")
    void testNullKeyOnPutThrows() {
        assertThrows(IllegalArgumentException.class, () -> cache.put(null, "value"));
    }

    @Test
    @DisplayName("Blank key on get should throw IllegalArgumentException")
    void testBlankKeyOnGetThrows() {
        assertThrows(IllegalArgumentException.class, () -> cache.get("  "));
    }

    @Test
    @DisplayName("Zero TTL on put should throw IllegalArgumentException")
    void testZeroTtlThrows() {
        assertThrows(IllegalArgumentException.class, () -> cache.put("k", "v", 0));
    }

    @Test
    @DisplayName("Negative TTL on put should throw IllegalArgumentException")
    void testNegativeTtlThrows() {
        assertThrows(IllegalArgumentException.class, () -> cache.put("k", "v", -10));
    }

    

    @Test
    @DisplayName("Concurrent puts and gets should not produce data corruption")
    void testConcurrentPutsAndGets() throws InterruptedException {
        int threads   = 20;
        int opsEach   = 50;
        LRUCacheStore concurrentCache = new LRUCacheStore(500, 60);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch  = new CountDownLatch(threads);
        AtomicInteger exceptions  = new AtomicInteger(0);

        ExecutorService pool = Executors.newFixedThreadPool(threads);
        for (int t = 0; t < threads; t++) {
            final int threadId = t;
            pool.submit(() -> {
                try {
                    startLatch.await();
                    for (int i = 0; i < opsEach; i++) {
                        String key = "key-" + threadId + "-" + i;
                        concurrentCache.put(key, "value-" + i);
                        concurrentCache.get(key);
                    }
                } catch (Exception e) {
                    exceptions.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await();
        pool.shutdown();

        assertEquals(0, exceptions.get(), "No exceptions should occur under concurrent access");
    }

    @Test
    @DisplayName("Concurrent writes to the same key should not corrupt the value")
    void testConcurrentWritesSameKey() throws InterruptedException {
        int threads = 10;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch  = new CountDownLatch(threads);
        ExecutorService pool = Executors.newFixedThreadPool(threads);

        for (int i = 0; i < threads; i++) {
            final String value = "value-" + i;
            pool.submit(() -> {
                try {
                    startLatch.await();
                    cache.put("shared-key", value);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        doneLatch.await();
        pool.shutdown();

        
        assertTrue(cache.get("shared-key").isPresent(),
                "shared-key should still be present after concurrent writes");
    }
}