package com.ducquyet.ecommerce_platform.modules.notification.consumer;

import com.ducquyet.ecommerce_platform.event_contract.auth.EmailChangedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.PasswordChangedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.ProcessedEventService;
import com.ducquyet.ecommerce_platform.modules.notification.EmailNotificationSender;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AccountSecurityNotificationConsumer {
    private final ProcessedEventService processedEventService;
    private final EmailNotificationSender emailSender;
    private final ObjectMapper objectMapper;


    @KafkaListener(topics = "auth.email_changed", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void consumeEmailChanged(String payload) {
        EmailChangedEvent event = objectMapper.readValue(payload, EmailChangedEvent.class);
        if (!processedEventService.tryMarkProcessed(event.eventId(), "email-change-notification-consumer")) {
            return;
        }
        if (event.previousEmail() != null && !event.previousEmail().isBlank()) {
            emailSender.send(event.previousEmail(), "Địa chỉ email đã thay đổi", "auth/email-changed", Map.of(
                    "heading", "Địa chỉ email đã thay đổi",
                    "body", "Email đăng nhập tài khoản của bạn vừa được thay đổi.",
                    "textContent", "Email đăng nhập tài khoản của bạn vừa được thay đổi. Nếu không phải bạn, hãy liên hệ hỗ trợ."
            ));
        }
        emailSender.send(event.email(), "Cập nhật địa chỉ email thành công", "auth/email-changed", Map.of(
                "heading", "Cập nhật địa chỉ email thành công",
                "body", "Địa chỉ này hiện được dùng cho tài khoản Ecommerce của bạn.",
                "textContent", "Địa chỉ này hiện được dùng cho tài khoản Ecommerce của bạn. Nếu không phải bạn, hãy liên hệ hỗ trợ."
        ));
    }

    @KafkaListener(topics = "auth.password_changed", groupId = "${spring.kafka.consumer.group-id}")
    @Transactional
    public void consumePasswordChanged(String payload) {
        PasswordChangedEvent event = objectMapper.readValue(payload, PasswordChangedEvent.class);
        if (!processedEventService.tryMarkProcessed(event.eventId(), "password-change-notification-consumer")) {
            return;
        }
        emailSender.send(event.email(), "Mật khẩu đã được thay đổi", "auth/password-changed", Map.of(
                "textContent", "Mật khẩu tài khoản của bạn vừa được cập nhật. Nếu không phải bạn, hãy liên hệ hỗ trợ."
        ));
    }
}
