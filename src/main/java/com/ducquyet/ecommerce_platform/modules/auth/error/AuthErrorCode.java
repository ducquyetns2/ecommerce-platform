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
    INVALID_USER(HttpStatus.UNAUTHORIZED, "AUTH_INVALID_USER", "Invalid user"),
    FORGOT_PASSWORD_RESEND_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "AUTH_FORGOT_PASSWORD_RESEND_LIMITED", "forgot password request resend limit reached"),
    VERIFICATION_CHALLENGE_INVALID(HttpStatus.BAD_REQUEST, "AUTH_VERIFICATION_CHALLENGE_INVALID", "Verification challenge is invalid"),
    VERIFICATION_CHALLENGE_CLOSED(HttpStatus.CONFLICT, "AUTH_VERIFICATION_CHALLENGE_CLOSED", "Verification challenge is no longer active"),
    VERIFICATION_RESEND_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "AUTH_VERIFICATION_RESEND_LIMITED", "Verification resend limit reached");

    private final HttpStatus status;
    private final String code;
    private final String title;
}
