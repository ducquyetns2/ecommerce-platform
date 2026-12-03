package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Entity
@Table(name="refresh_tokens")
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class RefreshToken extends BaseEntity {
    protected RefreshToken() {

    }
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

    public void revoke() {
        revoked = true;
    }
}
