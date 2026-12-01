package com.ducquyet.ecommerce_platform.infrustructure.outbox.repository;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.entity.OutboxEvent;

import java.util.List;

public interface OutboxRepositoryCustom {
    List<OutboxEvent> claimBatch(int batchSize);
    int markPublished(String eventId);
    int markFailed(String eventId, int retryCount);
    int scheduleRetry(String eventId, int retryCount,long delaySeconds);
    int recoverExpiredEvents();
    int deletePublishedEvents(int batchSize,int retentionDays);
}
