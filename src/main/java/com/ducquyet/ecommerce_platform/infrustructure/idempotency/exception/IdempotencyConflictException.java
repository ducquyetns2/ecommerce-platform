package com.ducquyet.ecommerce_platform.infrustructure.idempotency.exception;

import com.ducquyet.ecommerce_platform.common.error.CommonErrorCode;
import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;

public class IdempotencyConflictException extends BusinessException {
    public IdempotencyConflictException(String message) {
        super(CommonErrorCode.CONFLICT_REQUEST, message);
    }
}
