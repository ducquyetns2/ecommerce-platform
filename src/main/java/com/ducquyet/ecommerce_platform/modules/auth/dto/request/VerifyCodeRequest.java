package com.ducquyet.ecommerce_platform.modules.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record VerifyCodeRequest(
        @NotBlank String challengeId,
        @NotBlank
        String code
) {
}
