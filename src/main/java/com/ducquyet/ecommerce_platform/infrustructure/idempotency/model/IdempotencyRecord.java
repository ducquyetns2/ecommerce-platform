package com.ducquyet.ecommerce_platform.infrustructure.idempotency.model;

import com.ducquyet.ecommerce_platform.common.persistence.BaseEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class IdempotencyRecord extends BaseEntity {
    private String idempotencyId;
    IdempotencyStatus status;
    String requestHash;
    String response;
}
