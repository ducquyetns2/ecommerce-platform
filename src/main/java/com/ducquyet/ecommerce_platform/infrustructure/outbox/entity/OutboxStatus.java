package com.ducquyet.ecommerce_platform.infrustructure.outbox.entity;

public enum OutboxStatus {
    PENDING,
    PROCESSING,
    PUBLISHED,
    FAILED
}
