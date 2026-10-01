package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.common.error.exceptions.ResourceNotFoundException;
import com.ducquyet.ecommerce_platform.modules.auth.entity.Role;
import com.ducquyet.ecommerce_platform.modules.auth.entity.UserRole;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import com.ducquyet.ecommerce_platform.modules.auth.repository.RoleRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;

    private Role getRoleByUserRole(RoleType role) {
        return roleRepository.findByType(role)
                .orElseThrow(() -> new ResourceNotFoundException(
                        role.getRoleName() + " not found"));
    }

    @Cacheable(value = "roles", key = "#userId")
    public Set<String> getRoleNames(String userId) {
        return userRoleRepository.findRoleNamesByUserId(userId);
    }

    public void assignRole(String userId, RoleType type) {
        var role = getRoleByUserRole(type);
        userRoleRepository.save(new UserRole(userId, role));
    }
}
