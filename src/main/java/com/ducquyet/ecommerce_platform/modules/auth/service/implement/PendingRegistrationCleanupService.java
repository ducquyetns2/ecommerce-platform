package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.repository.EmailVerificationChallengeRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.OtpCodeRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.UserCredentialRepository;
import com.ducquyet.ecommerce_platform.modules.auth.repository.UserRoleRepository;
import com.ducquyet.ecommerce_platform.modules.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class PendingRegistrationCleanupService {
    private final UserCredentialRepository userCredentialRepository;
    private final OtpCodeRepository otpCodeRepository;
    private final EmailVerificationChallengeRepository emailVerificationChallengeRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserProfileRepository userProfileRepository;

    @Transactional
    public int deleteExpiredBatch(Instant now, int batchSize, int retentionDays) {
        Instant cutoff = now.minus(retentionDays, ChronoUnit.DAYS);
        int deletedUsers = 0;

        for (String userId : userCredentialRepository.findPendingUserIds(
                UserStatus.PENDING, cutoff, batchSize)) {
            var user = userCredentialRepository.findByUserIdForUpdate(userId).orElse(null);
            if (user == null || user.getStatus() != UserStatus.PENDING
                    || user.getCreatedAt().isAfter(cutoff)) {
                continue;
            }

            otpCodeRepository.deleteAllByUserId(userId);
            emailVerificationChallengeRepository.deleteAllByUserId(userId);
            userRoleRepository.deleteAllByUserId(userId);
            userProfileRepository.deleteAllByUserId(userId);
            userCredentialRepository.delete(user);
            deletedUsers++;
        }
        return deletedUsers;
    }
}
