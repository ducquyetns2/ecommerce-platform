package com.ducquyet.ecommerce_platform.modules.user.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import com.ducquyet.ecommerce_platform.modules.user.enumeration.Gender;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name="userProfiles")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
public class UserProfile extends AuditableEntity {
    @Column(unique=true, nullable=false)
    String userId;
    String fullName;
    String phoneNumber;
    @Enumerated(EnumType.STRING)
    Gender gender;
    LocalDate birthDate;
    String avatar;
    String avatarUrl;
}
