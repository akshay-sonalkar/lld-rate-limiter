package com.lld.ratelimiter;

public interface RateLimiter {
    boolean allowRequest(String clientId);
    String getAlgorithm();
}