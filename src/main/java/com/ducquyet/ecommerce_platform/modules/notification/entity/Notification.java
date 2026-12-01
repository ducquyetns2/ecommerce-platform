package com.ducquyet.ecommerce_platform.modules.notification.entity;

import com.ducquyet.ecommerce_platform.common.persistence.AuditableEntity;
import com.ducquyet.ecommerce_platform.modules.notification.enumeration.NotificationType;
import jakarta.persistence.Entity;
import lombok.*;
import lombok.experimental.FieldDefaults;


@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@FieldDefaults(level= AccessLevel.PRIVATE)
public class Notification extends AuditableEntity {
    String name;
    NotificationType type;
    String userId;
    String message;
    String data;
    @Builder.Default
    boolean read=false;
}
