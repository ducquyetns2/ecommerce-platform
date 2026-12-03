package com.ducquyet.ecommerce_platform.modules.auth.model;

import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;

public record UserAuthenticationState(UserStatus status, long authVersion) {
    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }
}
