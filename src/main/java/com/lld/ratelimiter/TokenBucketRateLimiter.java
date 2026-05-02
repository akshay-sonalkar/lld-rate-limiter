package com.lld.ratelimiter;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token Bucket: each client has a bucket refilled at a fixed rate.
 * Allows bursting up to bucketCapacity tokens.
 */
public class TokenBucketRateLimiter implements RateLimiter {
    private final int bucketCapacity;
    private final double refillRatePerSecond;

    private final Map<String, Double> tokens     = new ConcurrentHashMap<>();
    private final Map<String, Long>   lastRefill  = new ConcurrentHashMap<>();

    public TokenBucketRateLimiter(int bucketCapacity, double refillRatePerSecond) {
        this.bucketCapacity = bucketCapacity;
        this.refillRatePerSecond = refillRatePerSecond;
    }

    @Override public synchronized boolean allowRequest(String clientId) {
        long now = System.currentTimeMillis();
        tokens.putIfAbsent(clientId, (double) bucketCapacity);
        lastRefill.putIfAbsent(clientId, now);

        long elapsed = now - lastRefill.get(clientId);
        double newTokens = (elapsed / 1000.0) * refillRatePerSecond;
        double current = Math.min(bucketCapacity, tokens.get(clientId) + newTokens);
        lastRefill.put(clientId, now);

        if (current >= 1.0) {
            tokens.put(clientId, current - 1.0);
            return true;
        }
        tokens.put(clientId, current);
        return false;
    }

    @Override public String getAlgorithm() { return "TokenBucket(cap=" + bucketCapacity + ", rate=" + refillRatePerSecond + "/s)"; }
}
