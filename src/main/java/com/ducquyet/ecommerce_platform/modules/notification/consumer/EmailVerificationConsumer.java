package com.ducquyet.ecommerce_platform.modules.notification.consumer;

import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.ProcessedEventService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class EmailVerificationConsumer {
    private final ProcessedEventService processedEventService;
    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;
    @Value("${app.notifications.from}")
    private String sender;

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
        try {
            var message = new SimpleMailMessage();
            message.setFrom(sender);
            message.setTo(event.email());
            message.setSubject("Verify your email address");
            message.setText("Your email verification code is: " + event.code());
            mailSender.send(message);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not deliver email verification notification", exception);
        }
    }
}
