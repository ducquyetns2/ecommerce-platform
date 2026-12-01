package com.ducquyet.ecommerce_platform.modules.notification.repository;

import com.ducquyet.ecommerce_platform.modules.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification,Long> {
}
