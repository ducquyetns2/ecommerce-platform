package com.ducquyet.ecommerce_platform.modules.user.entity;

import com.ducquyet.ecommerce_platform.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name="addresses")
@Getter
@Setter
@Builder
public class Address extends BaseEntity {
    @Column(unique = true,nullable = false)
    Long userId;
    @Column(nullable = false)
    String receiverName;
    @Column(nullable = false)
    String phoneNumber;
    @Column(nullable = false)
    String address;
    Boolean isDefault;
}
