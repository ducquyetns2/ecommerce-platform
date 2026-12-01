package com.ducquyet.ecommerce_platform.modules.notification.listener;

import com.ducquyet.ecommerce_platform.modules.notification.entity.Notification;
import com.ducquyet.ecommerce_platform.modules.notification.enumeration.NotificationType;
import com.ducquyet.ecommerce_platform.modules.notification.service.SseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class EmailNotificationHandler {
    private final SseService sseService;

    @TransactionalEventListener(phase= TransactionPhase.AFTER_COMMIT)
    public void handleNotification(Notification notification) {
        switch (notification.getType()) {
            case NotificationType.SSE ->
                    sseService.sendToUser(notification.getUserId(), notification.getName(), notification.getData());
            default -> {

            }
        }
    }
}
