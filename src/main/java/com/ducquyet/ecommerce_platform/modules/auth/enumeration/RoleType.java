package com.ducquyet.ecommerce_platform.modules.auth.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RoleType {
    USER("USER","User role for standard User"),
    STAFF("STAFF","staff role for Staff"),
    ADMIN("ADMIN","Admin role for Admin"),;
    private final String code;
    private final String description;

}
