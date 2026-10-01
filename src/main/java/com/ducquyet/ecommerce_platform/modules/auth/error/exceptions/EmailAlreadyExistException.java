package com.ducquyet.ecommerce_platform.modules.auth.error.exceptions;

import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import com.ducquyet.ecommerce_platform.modules.auth.error.AuthErrorCode;

public class EmailAlreadyExistException extends BusinessException {
    public EmailAlreadyExistException(String email) {
        super(AuthErrorCode.EMAIL_EXISTED,
                email + " already exists");
    }
}
