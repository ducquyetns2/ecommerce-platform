package com.ducquyet.ecommerce_platform.modules.auth.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import com.ducquyet.ecommerce_platform.common.persistence.BaseEntity;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.AuthProvider;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Entity
@Table(
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_provider_subject",
                        columnNames = {"provider", "subject"})
        }
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@lombok.AllArgsConstructor(access = lombok.AccessLevel.PACKAGE)
@Getter
public class UserIdentity extends AuditableEntity {
    protected UserIdentity() {

    }

    @Enumerated(EnumType.STRING)
    AuthProvider provider;
    @Column(nullable = false)
    String subject;
    @Column(nullable = false)
    String email;
    String userId;
}
