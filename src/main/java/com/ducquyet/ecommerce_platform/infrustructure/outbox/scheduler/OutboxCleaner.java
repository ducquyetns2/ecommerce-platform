package com.ducquyet.ecommerce_platform.infrustructure.outbox.scheduler;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxService;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.ProcessedEventServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.outbox", name = "enabled", havingValue = "true")
@Slf4j
public class OutboxCleaner {
    private final OutboxService outboxService;
    private final ProcessedEventServiceImpl processedEventService;
    private static final int BATCH_SIZE = 500;
    private static final int RETENTION_DAYS = 7;

    @Scheduled(cron = "0 30 2 * * *")
    public void purgePublishedEvents() {
        int deleted;
        int totalDeleted = 0;
        do {
            deleted = outboxService.deletePublishedEvents(BATCH_SIZE, RETENTION_DAYS);
            totalDeleted += deleted;
        } while (deleted == BATCH_SIZE);

        if (totalDeleted > 0) {
            log.info("Deleted {} expired or revoked published events", totalDeleted);
        }
    }
    @Scheduled(cron = "0 30 2 * * *")
    public void purgeProcessedEvents() {
        int deleted;
        int totalDeleted = 0;
        do {
            deleted = processedEventService.deleteBatch(BATCH_SIZE,RETENTION_DAYS);
            totalDeleted += deleted;
        } while (deleted == BATCH_SIZE);

        if (totalDeleted > 0) {
            log.info("Deleted {} expired or revoked processed events", totalDeleted);
        }
    }
}
