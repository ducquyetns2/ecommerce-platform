package com.ducquyet.ecommerce_platform.modules.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "opaque")
public record OpaqueProperties(
        Long otpExpirationMinutes,
        Long challengeTtlHours,
        Long resendCooldownSeconds,
        Long resendWindowSeconds,
        Integer maxResends,
        Long credentialChallengeTtlMinutes,
        Long resetTokenTtlMinutes
) {
}
