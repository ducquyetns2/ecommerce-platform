package com.ducquyet.ecommerce_platform.modules.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ResendCodeRequest(@NotBlank String challengeId) {
}
