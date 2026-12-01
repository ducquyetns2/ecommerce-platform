package com.ducquyet.ecommerce_platform.modules.user.dto.request;

import com.ducquyet.ecommerce_platform.common.model.Email;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record ChangeEmailRequest(@NotNull @Valid Email newEmail) {
}
