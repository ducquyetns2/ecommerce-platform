package com.ducquyet.ecommerce_platform.modules.auth.dto.request;

import com.ducquyet.ecommerce_platform.common.model.Email;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record ForgotPasswordRequest(
        @NotNull
        @Valid
        Email email
) {
}
