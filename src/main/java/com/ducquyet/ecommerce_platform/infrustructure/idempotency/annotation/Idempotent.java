package com.ducquyet.ecommerce_platform.infrustructure.idempotency.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {
    long processingTtlSeconds() default 3000;

    long resultTtlSeconds() default 86400;
}
