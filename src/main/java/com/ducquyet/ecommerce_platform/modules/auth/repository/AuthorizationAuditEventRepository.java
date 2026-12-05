package com.ducquyet.ecommerce_platform.modules.auth.repository;

import com.ducquyet.ecommerce_platform.modules.auth.entity.AuthorizationAuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorizationAuditEventRepository extends JpaRepository<AuthorizationAuditEvent, Long> {
}
