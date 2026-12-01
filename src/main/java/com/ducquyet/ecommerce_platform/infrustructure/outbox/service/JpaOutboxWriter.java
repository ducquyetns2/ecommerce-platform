package com.ducquyet.ecommerce_platform.infrustructure.outbox.service;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.repository.OutboxEventRepository;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class JpaOutboxWriter implements OutboxWriter {
    private final OutboxEventRepository repository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void save(String eventId,String aggregateType, String aggregateId, String topic, Object payload) {
        repository.save(new OutboxEvent(eventId,aggregateType, aggregateId
                , topic, objectMapper.writeValueAsString(payload))
        );
    }
}
