package com.lld.ratelimiter;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sliding Window Log: tracks exact timestamps of each request.
 * Most accurate — no boundary burst issue. Higher memory usage.
 */
public class SlidingWindowRateLimiter implements RateLimiter {
    private final int maxRequests;
    private final long windowSizeMs;

    private final Map<String, Deque<Long>> requestLogs = new ConcurrentHashMap<>();

    public SlidingWindowRateLimiter(int maxRequests, long windowSizeMs) {
        this.maxRequests = maxRequests;
        this.windowSizeMs = windowSizeMs;
    }

    @Override public synchronized boolean allowRequest(String clientId) {
        long now = System.currentTimeMillis();
        requestLogs.putIfAbsent(clientId, new ArrayDeque<>());
        Deque<Long> log = requestLogs.get(clientId);

        // Remove timestamps outside the window
        while (!log.isEmpty() && now - log.peekFirst() >= windowSizeMs) {
            log.pollFirst();
        }

        if (log.size() < maxRequests) {
            log.addLast(now);
            return true;
        }
        return false;
    }

    @Override public String getAlgorithm() { return "SlidingWindow(max=" + maxRequests + ", window=" + windowSizeMs + "ms)"; }
}
