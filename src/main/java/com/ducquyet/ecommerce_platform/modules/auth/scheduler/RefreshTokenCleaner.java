package com.ducquyet.ecommerce_platform.modules.auth.scheduler;

import com.ducquyet.ecommerce_platform.modules.auth.service.implement.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenCleaner {
    private static final int BATCH_SIZE = 500;
    private static final int RETENTION_DAYS = 7;
    private final RefreshTokenService refreshTokenService;

    @Scheduled(cron = "0 0 3 * * *")
    public void cleanup() {
        int deleted;
        int totalDeleted = 0;
        do {
            deleted = refreshTokenService.deleteExpiredOrRevokedBatch(BATCH_SIZE, RETENTION_DAYS);
            totalDeleted += deleted;
        } while (deleted == BATCH_SIZE);

        if (totalDeleted > 0) {
            log.info("Deleted {} expired or revoked refresh tokens", totalDeleted);
        }
    }
}
