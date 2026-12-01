package com.ducquyet.ecommerce_platform.infrustructure.outbox.scheduler;

import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.ProcessedEventServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.outbox", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class ProcessedEventCleaner {
    private final ProcessedEventServiceImpl cleanupService;
    private static final int BATCH_SIZE = 500;
    private static final int RETENTION_DAYS = 15;

    @Scheduled(cron = "0 0 2 * * *")
    public void cleanup() {
        cleanupService.deleteBatch(BATCH_SIZE,RETENTION_DAYS);
    }
}
