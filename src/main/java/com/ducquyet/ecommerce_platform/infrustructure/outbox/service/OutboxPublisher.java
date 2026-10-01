package com.ducquyet.ecommerce_platform.infrustructure.outbox.service;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
public class OutboxPublisher {
    private final OutboxEventRepository outboxEventRepository;
    private final ApplicationEventPublisher publisher;

    @Scheduled(fixedDelay = 1000)
    public void publish() {
        Pageable pageable = PageRequest.of(0, 20);
        List<OutboxEvent> events=outboxEventRepository.
                findPendingEvents(pageable);
        for(OutboxEvent event:events){
            publisher.publishEvent(event);
        }
    }
}
