package com.ducquyet.ecommerce_platform.common.model;

import java.time.Instant;

public record SseEvent<T>(
        String eventId,
        String eventType,
        T data,
        Instant timestamp
) {}
