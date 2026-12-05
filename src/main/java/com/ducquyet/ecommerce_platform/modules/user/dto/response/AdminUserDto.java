package com.ducquyet.ecommerce_platform.modules.user.dto.response;

import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;

import java.time.Instant;
import java.util.Set;

public record AdminUserDto(String userId, String email, UserStatus status,
                           Set<String> roles, Instant createdAt) {
}
