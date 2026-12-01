package com.ducquyet.ecommerce_platform.infrustructure.outbox.service;

public interface ProcessedEventService {
    boolean tryMarkProcessed(String eventId, String consumerName);
}
