package com.ducquyet.ecommerce_platform.modules.auth.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ResendWindow {
    @Column(name = "last_sent_at", nullable = false)
    private Instant lastSentAt;

    @Column(name = "resend_window_started_at")
    private Instant windowStartedAt;

    @Column(name = "resends_in_window", nullable = false)
    private int resendsInWindow;

    private ResendWindow(Instant now) {
        this.lastSentAt = now;
        this.resendsInWindow = 0;
    }

    public static ResendWindow initial(Instant now) {
        return new ResendWindow(now);
    }

    public boolean canResend(Instant now, long cooldownSeconds, long windowSeconds, int maxResends) {
        boolean windowExpired = windowStartedAt == null
                || windowStartedAt.plusSeconds(windowSeconds).isBefore(now);
        return lastSentAt.plusSeconds(cooldownSeconds).isBefore(now)
                && (windowExpired || resendsInWindow < maxResends);
    }

    public void recordResend(Instant now, long windowSeconds) {
        if (windowStartedAt == null || windowStartedAt.plusSeconds(windowSeconds).isBefore(now)) {
            windowStartedAt = now;
            resendsInWindow = 0;
        }
        lastSentAt = now;
        resendsInWindow++;
    }
}
