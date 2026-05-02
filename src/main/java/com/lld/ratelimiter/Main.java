package com.lld.ratelimiter;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Token Bucket (capacity=5, refill=2/s) ===");
        RateLimiter tb = new TokenBucketRateLimiter(5, 2.0);
        for (int i = 1; i <= 8; i++) {
            boolean allowed = tb.allowRequest("clientA");
            System.out.printf("Request %d: %s%n", i, allowed ? "ALLOWED" : "DENIED");
        }
        System.out.println("Waiting 1 second for refill...");
        Thread.sleep(1000);
        System.out.printf("After wait: %s%n", tb.allowRequest("clientA") ? "ALLOWED" : "DENIED");

        System.out.println("\n=== Fixed Window (max=3 per 1000ms) ===");
        RateLimiter fw = new FixedWindowRateLimiter(3, 1000);
        for (int i = 1; i <= 5; i++) {
            System.out.printf("Request %d: %s%n", i, fw.allowRequest("clientB") ? "ALLOWED" : "DENIED");
        }

        System.out.println("\n=== Sliding Window (max=3 per 1000ms) ===");
        RateLimiter sw = new SlidingWindowRateLimiter(3, 1000);
        for (int i = 1; i <= 5; i++) {
            System.out.printf("Request %d: %s%n", i, sw.allowRequest("clientC") ? "ALLOWED" : "DENIED");
        }
    }
}
