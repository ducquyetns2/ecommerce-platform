package com.ducquyet.ecommerce_platform.infrustructure.outbox.service;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.repository.ProcessedEventRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProcessedEventServiceImpl implements ProcessedEventService {
    private final ProcessedEventRepository repository;

    @Override
    @Transactional
    public boolean tryMarkProcessed(String eventId, String consumerName) {
        int inserted = repository.markProcessed(eventId, consumerName);
        return inserted > 0;
    }
    @Transactional
    public int deleteBatch(int batchSize,int retentionDays) {
        return repository.deleteBatch(batchSize, retentionDays);
    }
}
