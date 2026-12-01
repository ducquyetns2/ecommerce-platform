package com.ducquyet.ecommerce_platform.infrustructure.outbox.service;

public interface OutboxWriter {
    void save(String eventId,String aggregateType, String aggregateId,String topic, Object payload);
}
