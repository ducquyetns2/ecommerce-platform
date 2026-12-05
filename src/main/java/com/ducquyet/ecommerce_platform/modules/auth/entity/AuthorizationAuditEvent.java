package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Table(name = "authorization_audit_events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class AuthorizationAuditEvent extends BaseEntity {
    @Column(name = "actor_user_id", nullable = false, length = 64)
    String actorUserId;

    @Column(name = "target_user_id", nullable = false, length = 64)
    String targetUserId;

    @Column(nullable = false, length = 64)
    String action;

    @Column(name = "before_value")
    String beforeValue;

    @Column(name = "after_value")
    String afterValue;

    @Column(name = "occurred_at", nullable = false)
    Instant occurredAt;

    public AuthorizationAuditEvent(String actorUserId, String targetUserId, String action,
                                   String beforeValue, String afterValue, Instant occurredAt) {
        this.actorUserId = actorUserId;
        this.targetUserId = targetUserId;
        this.action = action;
        this.beforeValue = beforeValue;
        this.afterValue = afterValue;
        this.occurredAt = occurredAt;
    }
}
