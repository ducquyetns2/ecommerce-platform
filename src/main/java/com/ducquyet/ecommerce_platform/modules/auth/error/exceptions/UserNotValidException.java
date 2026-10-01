package com.ducquyet.ecommerce_platform.modules.auth.error.exceptions;

import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import com.ducquyet.ecommerce_platform.modules.auth.error.AuthErrorCode;

public class UserNotValidException extends BusinessException {
    public UserNotValidException(String message) {
        super(AuthErrorCode.INVALID_USER, message);
    }
}
