package com.ducquyet.ecommerce_platform.infrustructure.outbox.service;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.repository.OutboxEventRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxService {
    private final OutboxEventRepository repository;
    private static final int MAX_RETRIES = 5;

    @Transactional
    public List<OutboxEvent> claimBatch(int batchSize) {
        return repository.claimBatch(batchSize);
    }

    @Transactional
    public void markPublished(String eventId) {
//        int updated = repository.markPublished(eventId);
//
//        if (updated != 1) {
//            throw new IllegalStateException(
//                    "Cannot mark event as PUBLISHED: " + eventId
//            );
//        }
        repository.markPublished(eventId);
    }

    @Transactional
    public void recoverExpiredEvents() {
        repository.recoverExpiredEvents();
    }
    @Transactional
    public int deletePublishedEvents(int batchSize,int retentionDays) {
        return repository.deletePublishedEvents(batchSize,retentionDays);
    }

    @Transactional
    public void retry(
            OutboxEvent event
    ) {

        int retryCount = event.getRetryCount() + 1;
        if (retryCount >= MAX_RETRIES) {

            repository.markFailed(
                    event.getEventId(),
                    retryCount
            );

            return;
        }

        long delay = Math.min(
                2L * (1L << Math.min(retryCount - 1, 10)),
                3600L
        );

        repository.scheduleRetry(
                event.getEventId(),
                retryCount,
                delay
        );
    }
}
