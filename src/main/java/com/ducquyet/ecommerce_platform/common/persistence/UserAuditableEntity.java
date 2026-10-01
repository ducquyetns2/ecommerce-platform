package com.ducquyet.ecommerce_platform.common.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;

@MappedSuperclass
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserAuditableEntity extends AuditableEntity {
    @CreatedBy
    @Column(updatable = false)
    Long createdBy;

    @LastModifiedBy
    @Column(insertable = false)
    Long lastModifiedBy;
}
