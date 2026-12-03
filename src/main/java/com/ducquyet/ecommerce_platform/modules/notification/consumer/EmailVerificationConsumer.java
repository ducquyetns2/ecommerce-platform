package com.ducquyet.ecommerce_platform.modules.notification.consumer;

import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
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
public class EmailVerificationConsumer {
    private final ProcessedEventService processedEventService;
    private final EmailNotificationSender emailSender;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "auth.email_verification_requested",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    @Transactional
    public void consume(String payload) {
        EmailVerificationRequestedEvent event = objectMapper.readValue(payload, EmailVerificationRequestedEvent.class);
        boolean shouldProcess = processedEventService.tryMarkProcessed(
                event.eventId(),
                "email-verification-consumer"
        );
        if(!shouldProcess) {
            return;
        }
        emailSender.send(event.email(), "Xác thực địa chỉ email", "auth/verify-email", Map.of(
                "code", event.code(),
                "textContent", "Mã xác thực email của bạn là: " + event.code()
        ));
    }
}
