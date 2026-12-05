package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;

public interface UserRoleAssignmentProjection {
    String getUserId();
    RoleType getRoleType();
}
