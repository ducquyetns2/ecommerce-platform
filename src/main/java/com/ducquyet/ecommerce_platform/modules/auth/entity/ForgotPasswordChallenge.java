package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ForgotPasswordStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Table(
        name = "forgot_password_challenges",
        uniqueConstraints = @UniqueConstraint(name = "uk_forgot_password_challenge_id", columnNames = "challenge_id"),
        indexes = @Index(name = "idx_forgot_password_user_status", columnList = "user_id,status")
)
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ForgotPasswordChallenge extends AuditableEntity {
    protected ForgotPasswordChallenge() {
    }

    @Column(name = "challenge_id", nullable = false, updatable = false, length = 36)
    String challengeId;

    @Column(name = "user_id", nullable = false, updatable = false, length = 64)
    String userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    ForgotPasswordStatus status;

    @Column(name = "expires_at", nullable = false)
    Instant expiresAt;

    @Embedded
    ResendWindow resendWindow;

    public static ForgotPasswordChallenge start(String challengeId, String userId, Instant now, Instant expiresAt) {
        return ForgotPasswordChallenge.builder()
                .challengeId(challengeId)
                .userId(userId)
                .status(ForgotPasswordStatus.PENDING_OTP)
                .expiresAt(expiresAt)
                .resendWindow(ResendWindow.initial(now))
                .build();
    }

    public boolean isExpiredAt(Instant now) {
        return expiresAt.isBefore(now);
    }

    public boolean canResend(Instant now, long cooldownSeconds, long windowSeconds, int maxResends) {
        return status == ForgotPasswordStatus.PENDING_OTP
                && !isExpiredAt(now)
                && resendWindow.canResend(now, cooldownSeconds, windowSeconds, maxResends);
    }

    public void recordResend(Instant now, long windowSeconds) {
        resendWindow.recordResend(now, windowSeconds);
    }

    public void markResetTokenIssued() {
        status = ForgotPasswordStatus.RESET_TOKEN_ISSUED;
    }

    public void markCompleted() {
        status = ForgotPasswordStatus.COMPLETED;
    }

    public void revoke() {
        status = ForgotPasswordStatus.REVOKED;
    }
}
