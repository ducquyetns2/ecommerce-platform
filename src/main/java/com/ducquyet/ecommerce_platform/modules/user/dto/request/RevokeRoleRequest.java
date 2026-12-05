package com.ducquyet.ecommerce_platform.modules.user.dto.request;

import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import jakarta.validation.constraints.NotNull;

public record RevokeRoleRequest(@NotNull RoleType roleType) {
}
