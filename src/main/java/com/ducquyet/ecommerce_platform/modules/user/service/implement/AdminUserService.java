package com.ducquyet.ecommerce_platform.modules.user.service.implement;

import com.ducquyet.ecommerce_platform.common.error.CommonErrorCode;
import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import com.ducquyet.ecommerce_platform.common.error.exceptions.UserNotFoundException;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.RolePermissionDto;
import com.ducquyet.ecommerce_platform.modules.auth.entity.AuthorizationAuditEvent;
import com.ducquyet.ecommerce_platform.modules.auth.entity.UserCredential;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.repository.AuthorizationAuditEventRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.UserCredentialRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.UserRoleAssignmentProjection;
import com.ducquyet.ecommerce_platform.modules.auth.repository.UserRoleRepository;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.RefreshTokenService;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.RoleService;
import com.ducquyet.ecommerce_platform.modules.user.dto.response.AdminUserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminUserService {
    private final UserCredentialRepository userCredentialRepository;
    private final UserRoleRepository userRoleRepository;
    private final RefreshTokenService refreshTokenService;
    private final AuthorizationAuditEventRepository auditEventRepository;
    private final RoleService roleService;

    @Transactional(readOnly = true)
    public Page<AdminUserDto> search(String search, Pageable pageable) {
        String normalizedSearch = search == null || search.isBlank() ? null : search.trim();
        Page<UserCredential> users =
                userCredentialRepository.searchByEmail(normalizedSearch, pageable);
        if (users.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, users.getTotalElements());
        }

        List<String> userIds = users.getContent().stream()
                .map(UserCredential::getUserId)
                .toList();
        Map<String, Set<String>> rolesByUser = getRolesByUserIds(userIds);
        return users.map(user -> toDto(user, rolesByUser.getOrDefault(user.getUserId(), Set.of())));
    }

    @Transactional(readOnly = true)
    public AdminUserDto get(String userId) {
        var user = userCredentialRepository.findByUserId(userId)
                .orElseThrow(() -> new UserNotFoundException("user is not found"));
        return toDto(user, roleService.getRoleNames(userId));
    }

    @Transactional(readOnly = true)
    public Set<String> getRoles(String userId) {
        if (!userCredentialRepository.existsByUserId(userId)) {
            throw new UserNotFoundException("user is not found");
        }
        return roleService.getRoleNames(userId);
    }
    @Transactional(readOnly = true)
    public Set<String> getAuthorities(String userId) {
        if (!userCredentialRepository.existsByUserId(userId)) {
            throw new UserNotFoundException("user is not found");
        }
        return roleService.getAuthorities(userId);
    }

    @Transactional
    @CacheEvict(cacheNames = "authorities", key = "#userId")
    public AdminUserDto updateStatus(String actorUserId, String userId, UserStatus nextStatus) {
        if (nextStatus != UserStatus.ACTIVE && nextStatus != UserStatus.LOCKED) {
            throw new BusinessException(CommonErrorCode.INVALID_REQUEST,
                    "Only ACTIVE and LOCKED status can be set by this endpoint");
        }

        var user = userCredentialRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new UserNotFoundException("user is not found"));

        UserStatus before = user.getStatus();
        if (before == UserStatus.DELETED || before == UserStatus.PENDING) {
            throw new BusinessException(CommonErrorCode.CONFLICT_REQUEST,
                    "Pending or deleted users cannot be changed by this endpoint");
        }
        if (before == nextStatus) {
            return toDto(user, roleService.getRoleNames(userId));
        }
        if (before == UserStatus.ACTIVE
                && userRoleRepository.existsByUserIdAndRole_Type(userId, RoleType.ADMIN)
                && userRoleRepository.countUsersByRoleTypeAndStatus(RoleType.ADMIN, UserStatus.ACTIVE) <= 1) {
            throw new BusinessException(CommonErrorCode.CONFLICT_REQUEST,
                    "The last active ADMIN account cannot be locked");
        }
        user.setStatus(nextStatus);
        if (nextStatus == UserStatus.LOCKED) {
            user.invalidateAccessTokens();
            refreshTokenService.revokeAllToken(userId);
        }
        auditEventRepository.save(new AuthorizationAuditEvent(actorUserId, userId,
                "USER_STATUS_UPDATED", before.name(), nextStatus.name(), Instant.now()));
        return toDto(user, roleService.getRoleNames(userId));
    }

    private Map<String, Set<String>> getRolesByUserIds(List<String> userIds) {
        Map<String, Set<String>> rolesByUser = new HashMap<>();
        for (UserRoleAssignmentProjection assignment : userRoleRepository.findAssignmentsByUserIds(userIds)) {
            rolesByUser.computeIfAbsent(assignment.getUserId(), ignored -> new HashSet<>())
                    .add(assignment.getRoleType().name());
        }
        return rolesByUser;
    }

    private AdminUserDto toDto(UserCredential user,
                               Set<String> roles) {
        return new AdminUserDto(user.getUserId(), user.getEmail(), user.getStatus(),
                Set.copyOf(roles), user.getCreatedAt());
    }
}
