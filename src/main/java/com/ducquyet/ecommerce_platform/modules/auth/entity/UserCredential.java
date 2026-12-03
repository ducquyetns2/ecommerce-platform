package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.AuthProvider;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserCredential extends AuditableEntity {
    protected UserCredential() {

    }

    @Column(nullable = false, unique = true, updatable = false)
    String userId;
    @Column(unique = true, nullable = false)
    @Email
    String email;
    String password;
    @Enumerated(EnumType.STRING)
    UserStatus status;
    @Builder.Default
    @Column(name = "auth_version", nullable = false)
    long authVersion = 0L;

    public void activate() {
        this.status = UserStatus.ACTIVE;
    }

    public boolean isActive() {
        return this.status == UserStatus.ACTIVE;
    }

    public void invalidateAccessTokens() {
        this.authVersion++;
    }
}
