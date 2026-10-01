package com.ducquyet.ecommerce_platform.common.error.exceptions;

import com.ducquyet.ecommerce_platform.common.error.CommonErrorCode;

public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String message) {
        super(CommonErrorCode.RESOURCE_NOT_FOUND, message);
    }
}
