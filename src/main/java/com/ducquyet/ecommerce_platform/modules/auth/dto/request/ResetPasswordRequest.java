package com.ducquyet.ecommerce_platform.modules.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(@NotBlank String challengeId,
                                   @NotBlank String resetToken,
                                   @NotBlank @Size(min = 6, max = 16, message = "Password should be between 6 to 16 characters") String newPassword) {
}
