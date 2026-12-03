package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.entity.ChangePasswordChallenge;
import com.ducquyet.ecommerce_platform.modules.auth.entity.ResendWindow;
import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.repository.ChangePasswordChallengeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class ChangePasswordChallengeService {
    private final ChangePasswordChallengeRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final OpaqueProperties opaqueProperties;

    public void create(String challengeId, String userId, String newPassword) {
        Instant now = Instant.now();
        var expiration = now.plus(opaqueProperties.credentialChallengeTtlMinutes(), ChronoUnit.MINUTES);
        var changePasswordInfo = ChangePasswordChallenge.builder()
                .userId(userId)
                .challengeId(challengeId)
                .newPasswordHash(passwordEncoder.encode(newPassword))
                .expiresAt(expiration)
                .resendWindow(ResendWindow.initial(now))
                .build();
        repository.save(changePasswordInfo);
    }

    public ChangePasswordChallenge getValidPasswordInfo(String challengeId, String userId) {
        var changePasswordInfo = repository.getByChallengeIdAndUserId(challengeId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Change password request do not match with request: " + challengeId));
        validate(changePasswordInfo);
        return changePasswordInfo;
    }

    public ChangePasswordChallenge getValidPasswordInfoForUpdate(String challengeId, String userId) {
        var info = repository.getByChallengeIdAndUserIdForUpdate(challengeId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Change password request is not active"));
        validate(info);
        return info;
    }

    public void revokeOpenRequests(String userId) {
        repository.revokeOpenRequests(userId);
    }

    private void validate(ChangePasswordChallenge changePasswordInfo) {
        if (changePasswordInfo.isExpired()) {
            throw new IllegalArgumentException("Change password request has expired");
        }
        if (changePasswordInfo.isCompleted() || changePasswordInfo.isRevoked()) {
            throw new IllegalArgumentException("change password request has already completed");
        }
    }
}
