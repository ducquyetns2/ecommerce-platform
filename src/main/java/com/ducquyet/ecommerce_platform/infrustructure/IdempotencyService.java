package com.ducquyet.ecommerce_platform.infrustructure;

import com.ducquyet.ecommerce_platform.infrustructure.idempotency.model.IdempotencyRecord;

import java.time.Duration;

public interface IdempotencyService {
    boolean acquire(String key,String requestHash,Duration ttl);

    void complete(String key, IdempotencyRecord record, Duration ttl);

    void delete(String key);
    IdempotencyRecord getValidRecord(String key,String requestHash);
}
