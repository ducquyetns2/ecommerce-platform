package com.ducquyet.ecommerce_platform.infrustructure.outbox.service;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class OutboxEventServiceImpl implements OutboxEventService {
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void save(String aggregateType, String eventType, Object event) {
        String payload = objectMapper.writeValueAsString(event);
        var outboxEvent = OutboxEvent.pending(aggregateType, eventType, payload);
        outboxEventRepository.save(outboxEvent);
    }
}
