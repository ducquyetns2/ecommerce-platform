package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name="change_password_challenges")
@Getter
@Setter
@Builder
@lombok.AllArgsConstructor(access = lombok.AccessLevel.PACKAGE)
public class ChangePasswordChallenge extends AuditableEntity {
    protected ChangePasswordChallenge() {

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
    boolean revoked;
    @Embedded
    ResendWindow resendWindow;

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public void markCompleted() {
        this.completed = true;
    }

    public boolean isUsable() {
        return !completed && !revoked && !isExpired();
    }

    public boolean canResend(Instant now, long cooldownSeconds, long windowSeconds, int maxResends) {
        return isUsable() && resendWindow.canResend(now, cooldownSeconds, windowSeconds, maxResends);
    }

    public void recordResend(Instant now, long windowSeconds) {
        resendWindow.recordResend(now, windowSeconds);
    }

    public void revoke() {
        this.revoked = true;
    }
}
