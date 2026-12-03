package com.ducquyet.ecommerce_platform.modules.auth.scheduler;

import com.ducquyet.ecommerce_platform.modules.auth.service.implement.AuthChallengeCleanupService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthChallengeCleaner {
    private static final int BATCH_SIZE = 500;
    private static final int RETENTION_DAYS = 7;

    private final AuthChallengeCleanupService cleanupService;

    @Scheduled(cron = "0 30 3 * * *")
    public void cleanup() {
        int otpCodes = 0;
        int resetPasswordInfos = 0;
        int changeEmailInfos = 0;
        int changePasswordInfos = 0;
        int emailVerificationChallenges = 0;
        int forgotPasswordChallenges = 0;
        int totalDeleted = 0;
        AuthChallengeCleanupService.CleanupBatch batch;

        do {
            batch = cleanupService.deleteExpiredBatch(Instant.now(), BATCH_SIZE, RETENTION_DAYS);
            otpCodes += batch.otpCodes();
            resetPasswordInfos += batch.resetPasswordChallenges();
            changeEmailInfos += batch.changeEmailChallenges();
            changePasswordInfos += batch.changePasswordChallenges();
            emailVerificationChallenges += batch.emailVerificationChallenges();
            forgotPasswordChallenges += batch.forgotPasswordChallenges();
            totalDeleted += batch.total();
        } while (batch.hasFullBatch(BATCH_SIZE));

        if (totalDeleted > 0) {
            log.info("Deleted expired auth data: otpCodes={}, resetPasswordInfos={}, changeEmailInfos={}, "
                            + "changePasswordInfos={}, emailVerificationChallenges={}, forgotPasswordChallenges={}",
                    otpCodes, resetPasswordInfos, changeEmailInfos,
                    changePasswordInfos, emailVerificationChallenges, forgotPasswordChallenges);
        }
    }
}
