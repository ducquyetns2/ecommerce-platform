package com.ducquyet.ecommerce_platform.modules.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(@NotBlank String challengeId,
                                   @NotBlank String resetToken, @NotBlank String newPassword) {
}
