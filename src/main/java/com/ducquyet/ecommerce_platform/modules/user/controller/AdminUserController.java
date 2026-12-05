package com.ducquyet.ecommerce_platform.modules.user.controller;

import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.RoleService;
import com.ducquyet.ecommerce_platform.modules.user.dto.request.AssignRoleRequest;
import com.ducquyet.ecommerce_platform.modules.user.dto.request.RevokeRoleRequest;
import com.ducquyet.ecommerce_platform.modules.user.dto.request.UpdateUserStatusRequest;
import com.ducquyet.ecommerce_platform.modules.user.dto.response.AdminUserDto;
import com.ducquyet.ecommerce_platform.modules.user.service.implement.AdminUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@Validated
public class AdminUserController {
    private final AdminUserService adminUserService;
    private final RoleService roleService;

    @GetMapping
    @PreAuthorize("hasAuthority('user.read')")
    public Page<AdminUserDto> search(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return adminUserService.search(search,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('user.read')")
    public AdminUserDto get(@PathVariable String userId) {
        return adminUserService.get(userId);
    }

    @GetMapping("/{userId}/roles")
    @PreAuthorize("hasAuthority('role.read')")
    public Set<String> getRoles(@PathVariable String userId) {
        return adminUserService.getRoles(userId);
    }

    @GetMapping("/{userId}/authorities")
    @PreAuthorize("hasAuthority('role.read')")
    public Set<String> getAuthorities(@PathVariable String userId) {
        return adminUserService.getAuthorities(userId);
    }

    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasAuthority('user.status.update')")
    public AdminUserDto updateStatus(@PathVariable String userId,
                                     @Valid @RequestBody UpdateUserStatusRequest request,
                                     @AuthenticationPrincipal UserPrincipal actor) {
        return adminUserService.updateStatus(actor.getUserId(), userId, request.status());
    }

    @PutMapping("/{userId}/roles")
    @PreAuthorize("hasAuthority('role.assign')")
    public ResponseEntity<Void> assignRole(@PathVariable String userId,
                                           @Valid @RequestBody AssignRoleRequest request,
                                           @AuthenticationPrincipal UserPrincipal actor) {
        roleService.assignRole(actor.getUserId(), userId, request.roleType());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/roles/{roleType}")
    @PreAuthorize("hasAuthority('role.revoke')")
    public ResponseEntity<Void> revokeRole(@PathVariable String userId,
                                           @Valid @RequestBody RevokeRoleRequest request,
                                           @AuthenticationPrincipal UserPrincipal actor) {
        roleService.revokeRole(actor.getUserId(), userId, request.roleType());
        return ResponseEntity.noContent().build();
    }
}
