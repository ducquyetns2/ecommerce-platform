package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.BaseEntity;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.PermissionCode;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Entity
@Table(name = "permissions", uniqueConstraints =
@UniqueConstraint(name = "uk_permission_code", columnNames = "code"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Permission extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    PermissionCode code;

    @Column(nullable = false)
    String description;

    public Permission(PermissionCode code, String description) {
        this.code = code;
        this.description = description;
    }
}
