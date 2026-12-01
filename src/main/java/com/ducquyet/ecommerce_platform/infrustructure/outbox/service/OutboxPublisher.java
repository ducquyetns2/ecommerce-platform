package com.ducquyet.ecommerce_platform.infrustructure.outbox.service;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class OutboxPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void publish(OutboxEvent event) {
        try {
            kafkaTemplate.send(
                    event.getTopic(),
                    event.getAggregateId(),
                    event.getPayload()
            ).get(10, TimeUnit.SECONDS);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Cannot publish event: " + event.getEventId(), e
            );
        }
    }
}
