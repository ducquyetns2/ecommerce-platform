package com.ducquyet.ecommerce_platform.modules.auth.enumeration;

import lombok.Getter;

@Getter
public enum RoleType {
    USER("USER"), STAFF("STAFF"), ADMIN("ADMIN");
    private final String roleName;

    RoleType(String roleName) {
        this.roleName = roleName;
    }
}
