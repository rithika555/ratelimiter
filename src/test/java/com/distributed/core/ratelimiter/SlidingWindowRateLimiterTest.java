package com.distributed.core.ratelimiter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;


class SlidingWindowRateLimiterTest {

   
    private SlidingWindowRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        
        rateLimiter = new SlidingWindowRateLimiter(3, 2, 1000);
    }

    
    @Test
    @DisplayName("First N requests within limit should be allowed")
    void testRequestsWithinLimitAreAllowed() {
        assertTrue(rateLimiter.isAllowed("user1"), "1st request should be allowed");
        assertTrue(rateLimiter.isAllowed("user1"), "2nd request should be allowed");
        assertTrue(rateLimiter.isAllowed("user1"), "3rd request should be allowed");
    }

    @Test
    @DisplayName("Request exceeding limit should be blocked")
    void testRequestExceedingLimitIsBlocked() {
        rateLimiter.isAllowed("user2");
        rateLimiter.isAllowed("user2");
        rateLimiter.isAllowed("user2");
        assertFalse(rateLimiter.isAllowed("user2"), "4th request should be blocked");
    }

    @Test
    @DisplayName("Different users should have independent windows")
    void testUserIsolation() {
        
        rateLimiter.isAllowed("userA");
        rateLimiter.isAllowed("userA");
        rateLimiter.isAllowed("userA");
        assertFalse(rateLimiter.isAllowed("userA"), "userA should be blocked");

        
        assertTrue(rateLimiter.isAllowed("userB"), "userB should be independent and allowed");
    }

    @Test
    @DisplayName("Window should slide and allow requests after expiry")
    void testWindowSlides() throws InterruptedException {
        rateLimiter.isAllowed("user3");
        rateLimiter.isAllowed("user3");
        rateLimiter.isAllowed("user3");
        assertFalse(rateLimiter.isAllowed("user3"), "Should be blocked after 3 requests");

        
        Thread.sleep(2100);

        assertTrue(rateLimiter.isAllowed("user3"), "Should be allowed after window expires");
    }

   
    @Test
    @DisplayName("getCurrentCount returns 0 for unknown user")
    void testGetCurrentCountUnknownUser() {
        assertEquals(0, rateLimiter.getCurrentCount("unknown-user"));
    }

    @Test
    @DisplayName("getCurrentCount reflects requests made")
    void testGetCurrentCountReflectsRequests() {
        rateLimiter.isAllowed("userC");
        rateLimiter.isAllowed("userC");
        assertEquals(2, rateLimiter.getCurrentCount("userC"));
    }

    

    @Test
    @DisplayName("resetUser clears window and allows fresh requests")
    void testResetUser() {
        rateLimiter.isAllowed("userD");
        rateLimiter.isAllowed("userD");
        rateLimiter.isAllowed("userD");
        assertFalse(rateLimiter.isAllowed("userD"), "Should be blocked before reset");

        rateLimiter.resetUser("userD");

        assertTrue(rateLimiter.isAllowed("userD"), "Should be allowed after reset");
    }

    
    @Test
    @DisplayName("Null userId should throw IllegalArgumentException")
    void testNullUserIdThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> rateLimiter.isAllowed(null));
    }

    @Test
    @DisplayName("Blank userId should throw IllegalArgumentException")
    void testBlankUserIdThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> rateLimiter.isAllowed("   "));
    }

    

    @Test
    @DisplayName("Concurrent requests from the same user should not exceed limit")
    void testConcurrencyDoesNotExceedLimit() throws InterruptedException {
        int threadCount    = 20;
        int maxRequests    = 3;
        SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(maxRequests, 60, 1000);

        AtomicInteger allowed = new AtomicInteger(0);
        AtomicInteger blocked = new AtomicInteger(0);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch  = new CountDownLatch(threadCount);

        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        for (int i = 0; i < threadCount; i++) {
            pool.submit(() -> {
                try {
                    startLatch.await();   
                    if (limiter.isAllowed("shared-user")) {
                        allowed.incrementAndGet();
                    } else {
                        blocked.incrementAndGet();
                    }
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

        assertEquals(maxRequests, allowed.get(),
                "Exactly maxRequests should be allowed regardless of concurrency");
        assertEquals(threadCount - maxRequests, blocked.get(),
                "Remaining requests should be blocked");
    }

    @Test
    @DisplayName("Concurrent requests from different users should not interfere")
    void testConcurrentDifferentUsers() throws InterruptedException {
        int userCount = 10;
        int requestsPerUser = 3;  
        SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(requestsPerUser, 60, 1000);

        AtomicInteger totalAllowed = new AtomicInteger(0);
        CountDownLatch doneLatch   = new CountDownLatch(userCount * requestsPerUser);
        ExecutorService pool       = Executors.newFixedThreadPool(userCount * requestsPerUser);

        for (int u = 0; u < userCount; u++) {
            final String userId = "concurrent-user-" + u;
            for (int r = 0; r < requestsPerUser; r++) {
                pool.submit(() -> {
                    try {
                        if (limiter.isAllowed(userId)) {
                            totalAllowed.incrementAndGet();
                        }
                    } finally {
                        doneLatch.countDown();
                    }
                });
            }
        }

        doneLatch.await();
        pool.shutdown();

        
        assertEquals(userCount * requestsPerUser, totalAllowed.get(),
                "Each user should get exactly their allowed quota");
    }

    

    @Test
    @DisplayName("getTrackedUserCount reflects number of distinct users seen")
    void testTrackedUserCount() {
        rateLimiter.isAllowed("u1");
        rateLimiter.isAllowed("u2");
        rateLimiter.isAllowed("u3");
        assertEquals(3, rateLimiter.getTrackedUserCount());
    }

    @Test
    @DisplayName("getMaxRequests and getWindowSizeSeconds return configured values")
    void testGetters() {
        SlidingWindowRateLimiter limiter = new SlidingWindowRateLimiter(5, 30, 500);
        assertEquals(5,   limiter.getMaxRequests());
        assertEquals(30,  limiter.getWindowSizeSeconds());
    }
}