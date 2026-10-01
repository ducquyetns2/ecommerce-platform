package com.ducquyet.ecommerce_platform.modules.auth.error;

import com.ducquyet.ecommerce_platform.common.error.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum AuthErrorCode implements ErrorCode {
    AUTHENTICATION_REQUIRED(HttpStatus.UNAUTHORIZED, "AUTH_AUTHENTICATION_REQUIRED", "Authentication required"),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "AUTH_INVALID_TOKEN", "Invalid token"),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "AUTH_TOKEN_EXPIRED", "Token has expired"),
    INVALID_CREDENTIAL(HttpStatus.UNAUTHORIZED, "AUTH_INVALID_CREDENTIAL", "Invalid credential"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "AUTH_FORBIDDEN", "Forbidden"),
    EMAIL_EXISTED(HttpStatus.BAD_REQUEST, "AUTH_EMAIL_EXISTED", "Email already exists"),
    INVALID_USER(HttpStatus.UNAUTHORIZED, "AUTH_INVALID_USER", "Invalid user");

    private final HttpStatus status;
    private final String code;
    private final String title;
}
