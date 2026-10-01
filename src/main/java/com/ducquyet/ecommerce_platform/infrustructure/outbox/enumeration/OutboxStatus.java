package com.ducquyet.ecommerce_platform.infrustructure.outbox.enumeration;

import lombok.Getter;

@Getter
public enum OutboxStatus {
    PENDING("PENDING"), PUBLISHED("PUBLISHED");
    private final String status;

    OutboxStatus(String status) {
        this.status = status;
    }
}
