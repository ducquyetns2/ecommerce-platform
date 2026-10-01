package com.ducquyet.ecommerce_platform.common.error.exceptions;

import com.ducquyet.ecommerce_platform.common.error.CommonErrorCode;

public class UserNotFoundException extends BusinessException {
    public UserNotFoundException(String message) {
        super(CommonErrorCode.USER_NOT_FOUND, message);
    }
}
