package com.ducquyet.ecommerce_platform.modules.auth.scheduler;

import com.ducquyet.ecommerce_platform.modules.auth.service.implement.PendingRegistrationCleanupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class PendingRegistrationCleaner {
    private static final int BATCH_SIZE = 500;
    private static final int RETENTION_DAYS = 1;

    private final PendingRegistrationCleanupService cleanupService;

    @Scheduled(cron = "0 45 * * * *")
    public void cleanup() {
        int deletedUsers = 0;
        int batch;
        do {
            batch = cleanupService.deleteExpiredBatch(Instant.now(), BATCH_SIZE, RETENTION_DAYS);
            deletedUsers += batch;
        } while (batch == BATCH_SIZE);

        if (deletedUsers > 0) {
            log.info("Deleted expired pending registrations: users={}", deletedUsers);
        }
    }
}
