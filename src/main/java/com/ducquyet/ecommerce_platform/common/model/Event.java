package com.ducquyet.ecommerce_platform.common.model;

public record Event(String aggregateType, String aggregateId, String eventType, Object event) {
}
