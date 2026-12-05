package com.ducquyet.ecommerce_platform.modules.user.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.dto.response.RolePermissionDto;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminRoleService {
    private final RoleService roleService;

    @Transactional(readOnly = true)
    public List<RolePermissionDto> listRoles() {
//        // Relation From Code
//        return Arrays.stream(RoleType.values())
//                .map(role -> new RolePermissionDto(
//                        role.name(), RoleService.permissionsFor(role).stream()
//                        .map(PermissionCode::getCode)
//                        .collect(Collectors.toSet())
//                )).collect(Collectors.toList());

        // Query Database
        return Arrays.stream(RoleType.values())
                .map(role -> new RolePermissionDto(
                        role.name(), roleService.getRolePermissions(role).stream()
                        .map(rolePermission -> {
                            var permissionCode = rolePermission.getPermission().getCode();
                            return permissionCode.getCode();
                        })
                        .collect(Collectors.toUnmodifiableSet())))
                .toList();
    }

    @Transactional(readOnly = true)
    public RolePermissionDto listAuthories(RoleType role) {
        return new RolePermissionDto(role.getCode(), roleService.getPermissionsOfRole(role));
    }
}
