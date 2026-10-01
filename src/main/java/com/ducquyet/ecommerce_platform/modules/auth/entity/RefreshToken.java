package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
public class RefreshToken extends BaseEntity {
    @Column(nullable = false, unique = true)
    String tokenHash;
    @Column(nullable = false)
    String userId;
    @Column(nullable = false)
    Instant expiresAt;
    boolean revoked;

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }

    public boolean isRevoked() {
        return Instant.now().isAfter(expiresAt);
    }

    public void revoke() {
        revoked = true;
    }
}
