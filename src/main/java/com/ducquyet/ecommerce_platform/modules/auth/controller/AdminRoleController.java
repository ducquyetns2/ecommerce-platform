package com.ducquyet.ecommerce_platform.modules.auth.controller;

import com.ducquyet.ecommerce_platform.modules.auth.dto.response.RolePermissionDto;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import com.ducquyet.ecommerce_platform.modules.user.service.implement.AdminRoleService;
import com.ducquyet.ecommerce_platform.modules.user.service.implement.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/roles")
@RequiredArgsConstructor
public class AdminRoleController {
    private final AdminRoleService adminUserService;

    @GetMapping
    @PreAuthorize("hasAuthority('role.read')")
    public List<RolePermissionDto> listRolesAndPermissions() {
        return adminUserService.listRoles();
    }
    @GetMapping("/{role}")
    @PreAuthorize("hasAuthority('role.read')")
    public RolePermissionDto listPermissions(@PathVariable RoleType role) {
        return adminUserService.listAuthories(role);
    }
}
