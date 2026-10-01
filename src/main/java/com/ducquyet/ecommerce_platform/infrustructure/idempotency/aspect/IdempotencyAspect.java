package com.ducquyet.ecommerce_platform.infrustructure.idempotency.aspect;

import com.ducquyet.ecommerce_platform.infrustructure.DigestService;
import com.ducquyet.ecommerce_platform.infrustructure.IdempotencyService;
import com.ducquyet.ecommerce_platform.infrustructure.idempotency.component.IdempotencyKeyProvider;
import com.ducquyet.ecommerce_platform.infrustructure.idempotency.component.IdempotencyPayloadResolver;
import com.ducquyet.ecommerce_platform.infrustructure.idempotency.exception.IdempotencyConflictException;
import com.ducquyet.ecommerce_platform.infrustructure.idempotency.annotation.Idempotent;
import com.ducquyet.ecommerce_platform.infrustructure.idempotency.model.IdempotencyRecord;
import com.ducquyet.ecommerce_platform.infrustructure.idempotency.model.IdempotencyStatus;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectMapper;

import java.lang.reflect.Type;
import java.time.Duration;

@Aspect
@Component
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE)
public class IdempotencyAspect {
    private final IdempotencyService idempotencyService;
    private final IdempotencyKeyProvider keyProvider;
    private final IdempotencyPayloadResolver payloadResolver;
    private final DigestService digestService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(idempotent)")
    public Object handle(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        String idempotencyKey = keyProvider.getRequiredKey();
        Object payload = payloadResolver.resolver(joinPoint);
        String requestHash = digestService.hash(payload);
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String redisKey = buildKey(idempotencyKey, signature);

        boolean acquired = idempotencyService.acquire(redisKey, requestHash,
                Duration.ofSeconds(idempotent.processingTtlSeconds()));
        if (!acquired) {
            var existing = idempotencyService.getValidRecord(redisKey, requestHash);
            if (existing.getStatus() == IdempotencyStatus.PROCESSING) {
                throw new IdempotencyConflictException("Request is already being processed");
            }
            return deserializeObject(existing.getResponse(),signature);
        }
        try {
            Object response = joinPoint.proceed();
            IdempotencyRecord record = IdempotencyRecord.builder()
                    .idempotencyId(idempotencyKey)
                    .requestHash(requestHash)
                    .status(IdempotencyStatus.SUCCESS)
                    .response(objectMapper.writeValueAsString(response))
                    .build();
            idempotencyService.complete(redisKey, record,
                    Duration.ofSeconds(idempotent.resultTtlSeconds()));
            return response;
        } catch (Throwable ex) {
            idempotencyService.delete(redisKey);
            throw ex;
        }
    }

    private String buildKey(String idempotencyKey,MethodSignature signature) {
        return signature.getDeclaringType().getSimpleName() +
                ":" +
                signature.getName() +
                ":" +
                idempotencyKey;
    }

    private Object deserializeObject(String jsonResponse,MethodSignature signature) {
        Type returnType = signature.getMethod().getGenericReturnType();
        JavaType javaType = objectMapper.getTypeFactory().constructType(returnType);
        return objectMapper.readValue(jsonResponse, javaType);
    }
}
