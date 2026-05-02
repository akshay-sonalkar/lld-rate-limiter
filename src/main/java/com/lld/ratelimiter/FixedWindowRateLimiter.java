package com.lld.ratelimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fixed Window Counter: counts requests per fixed time window.
 * Simple but allows burst at window boundaries.
 */
public class FixedWindowRateLimiter implements RateLimiter {
    private final int maxRequests;
    private final long windowSizeMs;

    private final Map<String, Integer> counts      = new ConcurrentHashMap<>();
    private final Map<String, Long>    windowStart = new ConcurrentHashMap<>();

    public FixedWindowRateLimiter(int maxRequests, long windowSizeMs) {
        this.maxRequests = maxRequests;
        this.windowSizeMs = windowSizeMs;
    }

    @Override public synchronized boolean allowRequest(String clientId) {
        long now = System.currentTimeMillis();
        windowStart.putIfAbsent(clientId, now);
        counts.putIfAbsent(clientId, 0);

        if (now - windowStart.get(clientId) >= windowSizeMs) {
            windowStart.put(clientId, now);
            counts.put(clientId, 0);
        }

        int count = counts.get(clientId);
        if (count < maxRequests) {
            counts.put(clientId, count + 1);
            return true;
        }
        return false;
    }

    @Override public String getAlgorithm() { return "FixedWindow(max=" + maxRequests + ", window=" + windowSizeMs + "ms)"; }
}
