package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.BaseEntity;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ForgotPasswordStatus;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.VerificationChallengeStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Table(
        name = "email_verification_challenges",
        uniqueConstraints = @UniqueConstraint(name = "uk_email_verification_challenge_id", columnNames = "challenge_id"),
        indexes = @Index(name = "idx_email_verification_user_status", columnList = "user_id,status")
)
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmailVerificationChallenge extends BaseEntity {

    @Column(name = "challenge_id", nullable = false, updatable = false, length = 36)
    String challengeId;

    @Column(name = "user_id", nullable = false, updatable = false, length = 64)
    String userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    VerificationChallengeStatus status;

    @Column(name = "expires_at", nullable = false)
    Instant expiresAt;

    @Embedded
    ResendWindow resendWindow;

    @Column(name = "verified_at")
    Instant verifiedAt;

    public static EmailVerificationChallenge start(String challengeId, String userId, Instant now, Instant expiresAt) {
        return EmailVerificationChallenge.builder()
                .challengeId(challengeId)
                .userId(userId)
                .status(VerificationChallengeStatus.PENDING)
                .expiresAt(expiresAt)
                .resendWindow(ResendWindow.initial(now))
                .build();
    }

    public boolean isPendingAt(Instant now) {
        return status == VerificationChallengeStatus.PENDING && expiresAt.isAfter(now);
    }

    public boolean isVerified() {
        return status == VerificationChallengeStatus.VERIFIED;
    }

    public boolean canResendAt(Instant now, long cooldownSeconds, long windowSeconds, int maxResends) {
        return isPendingAt(now)
                && resendWindow.canResend(now, cooldownSeconds, windowSeconds, maxResends);
    }

    public void recordResend(Instant now, long windowSeconds) {
        resendWindow.recordResend(now, windowSeconds);
    }

    public void markVerified(Instant now) {
        status = VerificationChallengeStatus.VERIFIED;
        verifiedAt = now;
    }
}
