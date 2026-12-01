package com.ducquyet.ecommerce_platform.infrustructure.idempotency.component;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class IdempotencyKeyProvider {
    public String getRequiredKey() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new IllegalStateException("No HTTP request context");
        }
        HttpServletRequest request = attributes.getRequest();
        String key=request.getHeader("idempotency-key");
        if(key == null || key.isBlank()){
            throw new IllegalArgumentException("Missing idempotency key in request header");
        }
        return key;
    }
}
