package com.ducquyet.ecommerce_platform.modules.auth.dto.request;

import com.ducquyet.ecommerce_platform.common.model.Email;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
        @NotNull
        @Valid
        Email email,
        @NotBlank(message = "Password cannot be empty")
        @Size(min = 6, max = 16, message = "Password should be between 6 to 16 characters")
        String password) {
}
