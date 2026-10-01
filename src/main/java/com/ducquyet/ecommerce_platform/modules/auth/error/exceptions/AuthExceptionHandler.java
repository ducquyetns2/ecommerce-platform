package com.ducquyet.ecommerce_platform.modules.auth.error.exceptions;

import com.ducquyet.ecommerce_platform.common.error.ProblemDetailFactory;
import com.ducquyet.ecommerce_platform.common.error.exceptions.UserNotFoundException;
import com.ducquyet.ecommerce_platform.modules.auth.error.AuthErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.naming.AuthenticationException;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
@Order(1)
public class AuthExceptionHandler {
    private final ProblemDetailFactory problemDetailFactory;

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleAuthenticationException(BadCredentialsException ex, HttpServletRequest request) {
        log.error(ex.getMessage(), ex);
        return problemDetailFactory.create(AuthErrorCode.INVALID_CREDENTIAL, "email or password incorrect", request.getRequestURI());
    }
    @ExceptionHandler(InternalAuthenticationServiceException.class)
    public ProblemDetail handleAuthenticationException(InternalAuthenticationServiceException ex, HttpServletRequest request) {
        log.error(ex.getMessage(), ex);
        return problemDetailFactory.create(AuthErrorCode.INVALID_CREDENTIAL, "email or password incorrect", request.getRequestURI());
    }
}
