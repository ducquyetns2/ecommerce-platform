package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@lombok.AllArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public class ResetPasswordInfo extends AuditableEntity {
    public ResetPasswordInfo() {

    }

    @Column(nullable = false, unique = true)
    String challengeId;
    @Column(nullable = false)
    String userId;
    @Column(nullable = false)
    String tokenHash;
    Instant expiresAt;
    boolean completed;

    public void markCompleted() {
        this.completed = true;
    }

    public boolean isExpired() {
        return expiresAt.isBefore(Instant.now());
    }
}
