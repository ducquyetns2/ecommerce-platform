package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OtpCode extends AuditableEntity {
    protected OtpCode() {

    }

    @Column(nullable = false)
    String challengeId;
    @Column(nullable = false)
    String userId;
    @Column(nullable = false)
    String hashCode;
    @Column(nullable = false)
    OtpPurpose purpose;
    @Column(nullable = false)
    Instant expiresAt;
    boolean used;
    boolean revoked;

    public void markUsed() {
        this.used = true;
    }
}
