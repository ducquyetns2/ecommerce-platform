package com.ducquyet.ecommerce_platform.modules.auth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@ConfigurationProperties("opaque")
public class OpaqueProperties {
    private Long refreshTokenExpiration;
    private Long additionalValidityMillis;
}
