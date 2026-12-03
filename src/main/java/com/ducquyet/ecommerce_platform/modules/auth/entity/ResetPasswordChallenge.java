package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Table(name = "reset_password_challenges")
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@lombok.AllArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public class ResetPasswordChallenge extends AuditableEntity {
    public ResetPasswordChallenge() {

    }

    @Column(nullable = false, unique = true)
    String challengeId;
    @Column(nullable = false)
    String userId;
    @Column(nullable = false)
    String tokenHash;
    Instant expiresAt;
    boolean completed;
    boolean revoked;

    public void markCompleted() {
        this.completed = true;
    }

    public void revoke() {
        this.revoked = true;
    }

    public boolean isExpired() {
        return expiresAt == null || expiresAt.isBefore(Instant.now());
    }
}
