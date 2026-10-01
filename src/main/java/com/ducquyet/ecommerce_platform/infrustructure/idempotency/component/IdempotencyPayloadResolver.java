package com.ducquyet.ecommerce_platform.infrustructure.idempotency.component;

import com.ducquyet.ecommerce_platform.infrustructure.idempotency.annotation.IdempotencyPayload;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Parameter;

@Component
public class IdempotencyPayloadResolver {
    public Object resolver(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Parameter[] parameters = signature.getMethod().getParameters();
        Object[] args = joinPoint.getArgs();
        Object payload = null;
        for (int i = 0; i < parameters.length; i++) {
            if (!parameters[i].isAnnotationPresent(IdempotencyPayload.class)) {
                continue;
            }
            if(payload != null) {
                throw new IllegalStateException("Only one @IdempotencyPayload annotation can be specified");
            }
            payload = args[i];
        }
        if(payload == null) {
            throw new IllegalStateException("No @IdempotencyPayload annotation found");
        }
        return payload;
    }
}
