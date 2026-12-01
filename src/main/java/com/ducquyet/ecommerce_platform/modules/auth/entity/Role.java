package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Role extends AuditableEntity {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    RoleType type;
    String description;
}
