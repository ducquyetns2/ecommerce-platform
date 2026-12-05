package com.ducquyet.ecommerce_platform.modules.user.dto.request;

import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusRequest(@NotNull UserStatus status) {
}
