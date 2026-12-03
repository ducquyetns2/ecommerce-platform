package com.ducquyet.ecommerce_platform.modules.notification.service;

import com.ducquyet.ecommerce_platform.modules.notification.entity.Notification;
import com.ducquyet.ecommerce_platform.modules.notification.enumeration.NotificationType;
import com.ducquyet.ecommerce_platform.modules.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;
    private final ApplicationEventPublisher publisher;
    private final ObjectMapper objectMapper;

    @Transactional
    public void createNotification(
            String name,
            NotificationType type,
            String receiverId,
            String message,
            Object data
    ) {
        Notification notification =Notification.builder()
                .name(name)
                .type(type)
                .userId(receiverId)
                .message(message)
                .data(objectMapper.writeValueAsString(data))
                .build();
        Notification saved = repository.save(notification);
        publisher.publishEvent(saved);
    }
}
