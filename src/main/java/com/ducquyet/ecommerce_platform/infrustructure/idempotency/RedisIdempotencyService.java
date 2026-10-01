package com.ducquyet.ecommerce_platform.infrustructure.idempotency;

import com.ducquyet.ecommerce_platform.infrustructure.IdempotencyService;
import com.ducquyet.ecommerce_platform.infrustructure.idempotency.exception.IdempotencyConflictException;
import com.ducquyet.ecommerce_platform.infrustructure.idempotency.model.IdempotencyRecord;
import com.ducquyet.ecommerce_platform.infrustructure.idempotency.model.IdempotencyStatus;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisIdempotencyService implements IdempotencyService {
    private final RedissonClient redissonClient;
    private static final String KEY_PREFIX = "idempotent:";

    @Override
    public boolean acquire(String key, String requestHash, Duration ttl) {
        RBucket<IdempotencyRecord> bucket = redissonClient.getBucket(buildRedisKey(key));
        IdempotencyRecord processing = IdempotencyRecord.builder()
                .requestHash(requestHash)
                .status(IdempotencyStatus.PROCESSING)
                .build();
        return bucket.setIfAbsent(processing, ttl);
    }

    private void validateRequestHash(IdempotencyRecord record, String requestHash) {
        if (!record.getRequestHash().equals(requestHash)) {
            throw new IdempotencyConflictException("Same Idempotency-Key was used " +
                    "with a different requests");
        }
    }

    @Override
    public void complete(String key, IdempotencyRecord record, Duration ttl) {
        RBucket<IdempotencyRecord> bucket = redissonClient.getBucket(buildRedisKey(key));
        bucket.set(record, ttl);
    }

    @Override
    public IdempotencyRecord getValidRecord(String key, String requestHash) {
        RBucket<IdempotencyRecord> bucket = redissonClient.getBucket(buildRedisKey(key));
        var existing = bucket.get();
        if (existing == null) {
            throw new IllegalStateException("Idempotency record expired");
        }
        validateRequestHash(existing, requestHash);
        return existing;
    }

    @Override
    public void delete(String key) {
        redissonClient.getBucket(buildRedisKey(key)).delete();
    }

    private String buildRedisKey(String key) {
        return KEY_PREFIX + key;
    }
}
