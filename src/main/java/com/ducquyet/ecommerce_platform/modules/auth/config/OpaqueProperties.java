package com.ducquyet.ecommerce_platform.modules.auth.config;


import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "opaque")
public record OpaqueProperties(
        Long refreshTokenExpiration,
        Long additionalValidityMillis,
        Long otpExpiration
) {
}
