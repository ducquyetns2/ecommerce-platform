package com.ducquyet.ecommerce_platform.infrustructure.outbox.scheduler;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxPublisher;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxService;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(prefix = "app.outbox", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class OutboxScheduler {
    private final OutboxService outboxService;
    private final OutboxPublisher kafkaPublisher;

    @Scheduled(fixedDelay = 1000)
    public void publishEvents() {
        List<OutboxEvent> events =
                outboxService.claimBatch(100);

        for (OutboxEvent event : events) {

            try {
                kafkaPublisher.publish(event);
                outboxService.markPublished(event.getEventId());

            } catch (Exception exception) {

                log.error(
                        "Failed to publish outbox event: {}",
                        event.getEventId(),
                        exception
                );

                outboxService.retry(event);
            }
        }
    }
    @Scheduled(fixedDelay = 30_000)
    public void recover() {
        outboxService.recoverExpiredEvents();
    }
}
