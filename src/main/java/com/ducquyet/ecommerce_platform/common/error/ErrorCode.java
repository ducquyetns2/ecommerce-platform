package com.ducquyet.ecommerce_platform.common.error;

import org.springframework.http.HttpStatus;

public interface ErrorCode {
    HttpStatus getStatus();
    String getCode();
    String getTitle();
}
