package com.ducquyet.ecommerce_platform.infrustructure.implement;

import com.ducquyet.ecommerce_platform.infrustructure.RateLimitService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RRateLimiter;
import org.redisson.api.RateType;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class RateLimitServiceImpl implements RateLimitService {
    private final RedissonClient redissonClient;

    @Override
    public boolean tryAcquire(String key, long permits, Duration interval) {
        RRateLimiter limiter=redissonClient.getRateLimiter(key);
        limiter.trySetRate(RateType.OVERALL, permits, interval);
        return limiter.tryAcquire();
    }

    @Override
    public boolean tryAcquire(String key, long permits, Duration interval, Duration keepAliveTime) {
        RRateLimiter limiter=redissonClient.getRateLimiter(key);
        limiter.trySetRate(RateType.OVERALL, permits, interval,keepAliveTime);
        return limiter.tryAcquire();
    }
}
