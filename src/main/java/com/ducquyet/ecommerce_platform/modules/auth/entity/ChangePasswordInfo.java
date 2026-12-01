package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@Builder
@lombok.AllArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public class ChangePasswordInfo extends AuditableEntity {
    protected ChangePasswordInfo() {

    }

    @Column(nullable = false)
    String userId;
    @Column(nullable = false,unique = true)
    String challengeId;
    @Column(nullable = false)
    String newPasswordHash;
    @Column(nullable = false)
    Instant expiresAt;
    boolean completed;

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public void markCompleted() {
        this.completed = true;
    }
}
