package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ChangeEmailStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Table(name="change_email_challenges")
@Getter
@Setter
@Builder
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChangeEmailChallenge extends AuditableEntity {
    protected ChangeEmailChallenge() {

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
    @Embedded
    ResendWindow resendWindow;

    public boolean isExpired() {
        return expiresAt == null || Instant.now().isAfter(expiresAt);
    }

    public boolean canResend(Instant now, long cooldownSeconds, long windowSeconds, int maxResends) {
        return !isExpired() && resendWindow.canResend(now, cooldownSeconds, windowSeconds, maxResends);
    }

    public void recordResend(Instant now, long windowSeconds) {
        resendWindow.recordResend(now, windowSeconds);
    }
}
