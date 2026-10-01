package com.ducquyet.ecommerce_platform.infrustructure;

import java.time.Duration;

public interface RateLimitService {
    boolean tryAcquire(String key, long permits, Duration interval);
    boolean tryAcquire(String key,long permits,Duration interval,Duration keepAliveTime);
}
