package com.ducquyet.ecommerce_platform.modules.auth.dto.response;

import java.util.Set;

public record RolePermissionDto(String role, Set<String> permissions) {
}
