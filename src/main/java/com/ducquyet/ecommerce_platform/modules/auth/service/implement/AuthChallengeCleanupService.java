package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class AuthChallengeCleanupService {
    private final OtpCodeRepository otpCodeRepository;
    private final ResetPasswordChallengeRepository resetPasswordChallengeRepository;
    private final ChangeEmailChallengeRepository changeEmailChallengeRepository;
    private final ChangePasswordChallengeRepository changePasswordChallengeRepository;
    private final EmailVerificationChallengeRepository emailVerificationChallengeRepository;
    private final ForgotPasswordChallengeRepository forgotPasswordChallengeRepository;

    @Transactional
    public CleanupBatch deleteExpiredBatch(Instant now, int batchSize, int retentionDays) {
        Instant cutoff = now.minus(retentionDays, ChronoUnit.DAYS);

        // Remove OTP rows first in case a deployment adds a foreign key to a challenge table.
        int otpCodes = otpCodeRepository.deleteExpiredBatch(cutoff, batchSize);
        int resetPasswordInfos = resetPasswordChallengeRepository.deleteExpiredBatch(cutoff, batchSize);
        int changeEmailInfos = changeEmailChallengeRepository.deleteExpiredBatch(cutoff, batchSize);
        int changePasswordInfos = changePasswordChallengeRepository.deleteExpiredBatch(cutoff, batchSize);
        int emailVerificationChallenges = emailVerificationChallengeRepository.deleteExpiredBatch(cutoff, batchSize);
        int forgotPasswordChallenges = forgotPasswordChallengeRepository.deleteExpiredBatch(cutoff, batchSize);

        return new CleanupBatch(otpCodes, resetPasswordInfos, changeEmailInfos, changePasswordInfos,
                emailVerificationChallenges, forgotPasswordChallenges);
    }

    public record CleanupBatch(
            int otpCodes,
            int resetPasswordChallenges,
            int changeEmailChallenges,
            int changePasswordChallenges,
            int emailVerificationChallenges,
            int forgotPasswordChallenges
    ) {
        public boolean hasFullBatch(int batchSize) {
            return otpCodes == batchSize
                    || resetPasswordChallenges == batchSize
                    || changeEmailChallenges == batchSize
                    || changePasswordChallenges == batchSize
                    || emailVerificationChallenges == batchSize
                    || forgotPasswordChallenges == batchSize;
        }

        public int total() {
            return otpCodes + resetPasswordChallenges + changeEmailChallenges + changePasswordChallenges
                    + emailVerificationChallenges + forgotPasswordChallenges;
        }
    }
}
