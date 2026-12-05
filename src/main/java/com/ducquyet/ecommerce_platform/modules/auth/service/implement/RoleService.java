package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.common.error.exceptions.ResourceNotFoundException;
import com.ducquyet.ecommerce_platform.common.error.exceptions.UserNotFoundException;
import com.ducquyet.ecommerce_platform.common.error.CommonErrorCode;
import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import com.ducquyet.ecommerce_platform.modules.auth.entity.*;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.PermissionCode;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.repository.AuthorizationAuditEventRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.PermissionRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.RolePermissionRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.RoleRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.UserCredentialRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoleService {
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final UserCredentialRepository userCredentialRepository;
    private final AuthorizationAuditEventRepository auditEventRepository;
    private final RefreshTokenService refreshTokenService;

    private Role getRoleByType(RoleType role) {
        return roleRepository.findByType(role)
                .orElseThrow(() -> new ResourceNotFoundException(
                        role.getCode() + " not found"));
    }

    @Cacheable(cacheNames = "authorities", key = "#userId")
    public Set<String> getAuthorities(String userId) {
        Set<String> authorities = new LinkedHashSet<>();
        userRoleRepository.findRoleNamesByUserId(userId)
                .forEach(role -> authorities.add("ROLE_" + role));
        authorities.addAll(permissionRepository.findCodesByUserId(userId));
        return Set.copyOf(authorities);
    }

    public Set<String> getPermissionsOfRole(RoleType role) {;
        return permissionRepository.findCodesByRoleType(role);
    }

    public Set<String> getRoleNames(String userId) {
        return userRoleRepository.findRoleNamesByUserId(userId);
    }

    @Transactional
    public void assignDefaultRole(String userId, RoleType type) {
        Role role = getRoleByType(type);
        if (!userRoleRepository.existsByUserIdAndRole_Type(userId, type)) {
            userRoleRepository.save(new UserRole(userId, role));
        }
    }

    @Transactional
    @CacheEvict(cacheNames = "authorities", key = "#targetUserId")
    public boolean assignRole(String actorUserId, String targetUserId, RoleType type) {
        UserCredential target = getTargetForUpdate(targetUserId);
        if (!target.isActive()) {
            throw new BusinessException(CommonErrorCode.CONFLICT_REQUEST,
                    "Roles can only be assigned to active users");
        }
        if (userRoleRepository.existsByUserIdAndRole_Type(targetUserId, type)) {
            return false;
        }
        Role role = getRoleByType(type);
        userRoleRepository.save(new UserRole(targetUserId, role));
        invalidateAuthorization(target);
        recordAudit(actorUserId, targetUserId, "ROLE_ASSIGNED", null, type.name());
        return true;
    }

    @Transactional
    @CacheEvict(cacheNames = "authorities", key = "#targetUserId")
    public boolean revokeRole(String actorUserId, String targetUserId, RoleType type) {
        UserCredential targetUser = getTargetForUpdate(targetUserId);
        if (!userRoleRepository.existsByUserIdAndRole_Type(targetUserId, type)) {
            return false;
        }
        if (type == RoleType.ADMIN && targetUser.isActive()
                && userRoleRepository.countUsersByRoleTypeAndStatus(RoleType.ADMIN, UserStatus.ACTIVE) <= 1) {
            throw new BusinessException(CommonErrorCode.CONFLICT_REQUEST,
                    "The last active ADMIN role cannot be revoked");
        }
        userRoleRepository.deleteByUserIdAndRole_Type(targetUserId, type);
        invalidateAuthorization(targetUser);
        recordAudit(actorUserId, targetUserId, "ROLE_REVOKED", type.name(), null);
        return true;
    }

    @Transactional(readOnly = true)
    public List<RolePermission> getRolePermissions() {
        return rolePermissionRepository.findAllWithPermissions();
    }

    @Transactional(readOnly = true)
    public List<RolePermission> getRolePermissions(RoleType roleType) {
        return rolePermissionRepository.findAllByRoleType(roleType);
    }

    @Transactional
    public void seedRoleCatalog() {
        for (RoleType roleType : RoleType.values()) {
            roleRepository.findByType(roleType)
                    .orElseGet(() -> roleRepository.save(
                                    new Role(roleType, roleType.getDescription())
                            )
                    );
        }
    }

    @Transactional
    public void seedPermissionCatalog() {
        for (PermissionCode permissionCode : PermissionCode.values()) {
            permissionRepository.findByCode(permissionCode)
                    .orElseGet(() -> permissionRepository.save(
                                    new Permission(
                                            permissionCode, permissionCode.getDescription())
                            )
                    );
        }

        for (RoleType roleType : RoleType.values()) {
            for (PermissionCode permissionCode : permissionsFor(roleType)) {
                if (!rolePermissionRepository.existsByRoleTypeAndPermission_Code(roleType, permissionCode.getCode())) {
                    var permission = getPermissionByCode(permissionCode);
                    rolePermissionRepository.save(new RolePermission(roleType, permission));
                }
            }
        }
    }

    private Permission getPermissionByCode(PermissionCode code) {
        return permissionRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(
                        code.getCode() + " not found"));
    }

    public static Set<PermissionCode> permissionsFor(RoleType roleType) {
        return switch (roleType) {
            case USER -> Set.of(PermissionCode.PROFILE_READ, PermissionCode.PROFILE_UPDATE,
                    PermissionCode.ORDER_CREATE, PermissionCode.ORDER_READ_OWN);
            case STAFF -> Set.of(PermissionCode.PRODUCT_READ, PermissionCode.PRODUCT_UPDATE,
                    PermissionCode.ORDER_READ_ALL, PermissionCode.ORDER_STATUS_UPDATE);
            case ADMIN -> Set.copyOf(Arrays.asList(PermissionCode.values()));
        };
    }

    private UserCredential getTargetForUpdate(String targetUserId) {
        return userCredentialRepository.findByUserIdForUpdate(targetUserId)
                .orElseThrow(() -> new UserNotFoundException("user is not found"));
    }

    private void invalidateAuthorization(UserCredential target) {
        target.invalidateAccessTokens();
        refreshTokenService.revokeAllToken(target.getUserId());
    }

    private void recordAudit(String actorUserId, String targetUserId, String action,
                             String beforeValue, String afterValue) {
        auditEventRepository.save(new AuthorizationAuditEvent(actorUserId, targetUserId,
                action, beforeValue, afterValue, Instant.now()));
    }
}
