package com.ducquyet.ecommerce_platform.common.error;

import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
@Order
public class GlobalExceptionHandler {
    private final ProblemDetailFactory problemDetailFactory;

    @ExceptionHandler(BusinessException.class)
    public ProblemDetail handleBusinessException(BusinessException ex, HttpServletRequest request) {
        log.error(ex.getMessage(), ex);
        return problemDetailFactory.create(ex.getErrorCode(), ex.getMessage(), request.getRequestURI());
    }

    // exception validation for @RequestBody (DTO)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<String> errors = ex.getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();
        log.error(ex.getMessage(), errors);
        return problemDetailFactory.create(CommonErrorCode.VALIDATION_ERROR, ex.getMessage(), request.getRequestURI(), errors);

    }

    // exception validate for @PathVariable, @RequestParam
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolationException(ConstraintViolationException ex, HttpServletRequest request) {
        log.error(ex.getMessage(), ex);
        return problemDetailFactory.create(CommonErrorCode.VALIDATION_ERROR, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
        log.error(ex.getMessage(), ex);
        return problemDetailFactory.create(CommonErrorCode.ILLEGAL_ARGUMENT, ex.getMessage(), request.getRequestURI());

    }
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleException(Exception ex, HttpServletRequest request) {
        log.error(ex.getMessage(), ex);
        return problemDetailFactory.create(CommonErrorCode.INTERNAL_SERVER_ERROR, "Internal server error", request.getRequestURI());
    }
}
