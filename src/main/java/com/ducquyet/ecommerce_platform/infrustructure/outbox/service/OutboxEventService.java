package com.ducquyet.ecommerce_platform.infrustructure.outbox.service;

public interface OutboxEventService {
    void save(String aggregateType, String eventType, Object payload);
}
