package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ChangeEmailStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChangeEmailInfo extends AuditableEntity {
    protected ChangeEmailInfo() {

    }
    @Column(nullable = false)
    String userId;
    @Column(nullable = false, unique = true)
    String challengeId;
    @Column(nullable = false)
    String newEmail;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    ChangeEmailStatus status;
    Instant expiresAt;

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}
