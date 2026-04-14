package com.distributed.core.ratelimiter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;


public class SlidingWindowRateLimiter {

    private static final Logger log = LoggerFactory.getLogger(SlidingWindowRateLimiter.class);

    private final int maxRequests;
    private final int windowSizeSeconds;
    private final long windowSizeMs;
    private final int maxTrackedUsers;

    private final ConcurrentHashMap<String, Deque<Long>> userTimestamps;
    private final ConcurrentHashMap<String, ReentrantLock> userLocks;
    private final AtomicInteger trackedUserCount;

    public SlidingWindowRateLimiter(int maxRequests, int windowSizeSeconds, int maxTrackedUsers) {
        this.maxRequests       = maxRequests;
        this.windowSizeSeconds = windowSizeSeconds;
        this.windowSizeMs      = (long) windowSizeSeconds * 1_000;
        this.maxTrackedUsers   = maxTrackedUsers;
        this.userTimestamps    = new ConcurrentHashMap<>();
        this.userLocks         = new ConcurrentHashMap<>();
        this.trackedUserCount  = new AtomicInteger(0);

        log.info("SlidingWindowRateLimiter initialised: maxRequests={}, windowSizeMs={}, maxTrackedUsers={}",
                maxRequests, windowSizeMs, maxTrackedUsers);
    }

    
    public boolean isAllowed(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId must not be null or blank");
        }

        userLocks.computeIfAbsent(userId, k -> new ReentrantLock());
        userTimestamps.computeIfAbsent(userId, k -> {
            trackedUserCount.incrementAndGet();
            maybeEvictStaleUsers();
            return new ArrayDeque<>();
        });

        ReentrantLock lock = userLocks.get(userId);
        lock.lock();
        try {
            long now         = Instant.now().toEpochMilli();
            long windowStart = now - windowSizeMs;
            Deque<Long> timestamps = userTimestamps.get(userId);

            
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= windowStart) {
                timestamps.pollFirst();
            }

            if (timestamps.size() < maxRequests) {
                timestamps.addLast(now);
                log.debug("ALLOWED userId={} | inWindow={}/{}", userId, timestamps.size(), maxRequests);
                return true;
            } else {
                log.debug("BLOCKED userId={} | inWindow={}/{}", userId, timestamps.size(), maxRequests);
                return false;
            }
        } finally {
            lock.unlock();
        }
    }

    
    public int getCurrentCount(String userId) {
        if (userId == null || userId.isBlank()) return 0;
        ReentrantLock lock = userLocks.get(userId);
        if (lock == null) return 0;
        lock.lock();
        try {
            Deque<Long> timestamps = userTimestamps.get(userId);
            if (timestamps == null) return 0;
            long windowStart = Instant.now().toEpochMilli() - windowSizeMs;
            return (int) timestamps.stream().filter(ts -> ts > windowStart).count();
        } finally {
            lock.unlock();
        }
    }

    
    public void resetUser(String userId) {
        ReentrantLock lock = userLocks.get(userId);
        if (lock != null) {
            lock.lock();
            try {
                userTimestamps.remove(userId);
                trackedUserCount.decrementAndGet();
            } finally {
                lock.unlock();
            }
        }
        userLocks.remove(userId);
        log.info("Rate-limit state reset for userId={}", userId);
    }

    public int getTrackedUserCount() { return trackedUserCount.get(); }
    public int getMaxRequests()      { return maxRequests; }
    public int getWindowSizeSeconds(){ return windowSizeSeconds; }

    private void maybeEvictStaleUsers() {
        if (trackedUserCount.get() <= maxTrackedUsers) return;
        long windowStart = Instant.now().toEpochMilli() - windowSizeMs;
        log.info("maxTrackedUsers ({}) exceeded — evicting stale users", maxTrackedUsers);

        for (String uid : userTimestamps.keySet()) {
            ReentrantLock lock = userLocks.get(uid);
            if (lock == null || !lock.tryLock()) continue;
            try {
                Deque<Long> ts = userTimestamps.get(uid);
                if (ts != null && (ts.isEmpty() || ts.peekLast() <= windowStart)) {
                    userTimestamps.remove(uid);
                    trackedUserCount.decrementAndGet();
                }
            } finally {
                lock.unlock();
            }
        }
    }
}