package com.ducquyet.ecommerce_platform.infrustructure.outbox.scheduler;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.outbox", name = "enabled", havingValue = "true")
public class OutboxCleaner {
    private final OutboxService outboxService;
    private static final int BATCH_SIZE = 500;
    private static final int RETENTION_DAYS = 7;

    @Scheduled(cron = "0 30 2 * * *")
    public void purgePublishedRows() {
        outboxService.deletePublishedEvents(BATCH_SIZE, RETENTION_DAYS);
    }
}
