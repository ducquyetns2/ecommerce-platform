package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.BaseEntity;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "role_permissions", uniqueConstraints =
        @UniqueConstraint(name = "uk_role_permission", columnNames = {"role_type", "permission_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RolePermission extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(name = "role_type", nullable = false, length = 32)
    RoleType roleType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "permission_id", nullable = false)
    Permission permission;

    public RolePermission(RoleType roleType, Permission permission) {
        this.roleType = roleType;
        this.permission = permission;
    }
}
