# LLD: Rate Limiter

Three rate limiting algorithms implemented with the Strategy pattern.

## Algorithms

| Algorithm | How it Works | Pros | Cons |
|-----------|-------------|------|------|
| **Token Bucket** | Bucket refills at fixed rate; consume 1 token/request | Allows bursting; smooth | State per client |
| **Fixed Window** | Count resets every N ms | Simple, O(1) memory | Burst at window edges |
| **Sliding Window Log** | Track exact timestamps in a deque | Most accurate, no edge burst | More memory |

## Key Classes
| Class | Responsibility |
|-------|---------------|
| `RateLimiter` | Interface: `allowRequest(clientId)` |
| `TokenBucketRateLimiter` | Token bucket with configurable capacity and refill rate |
| `FixedWindowRateLimiter` | Fixed window counter |
| `SlidingWindowRateLimiter` | Sliding window log with deque |

## Design Patterns
- **Strategy** — all three implement `RateLimiter`; swap at runtime

## How to Run
```bash
javac -d out $(find src -name "*.java")
java -cp out com.lld.ratelimiter.Main
```
