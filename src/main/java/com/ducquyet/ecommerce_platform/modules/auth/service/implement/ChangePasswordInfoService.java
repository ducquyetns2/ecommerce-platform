package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.entity.ChangePasswordInfo;
import com.ducquyet.ecommerce_platform.modules.auth.repository.ChangePasswordInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class ChangePasswordInfoService {
    private final ChangePasswordInfoRepository repository;
    private final PasswordEncoder passwordEncoder;
    private static final int CHANGE_PASSWORD_REQUEST_DURATION = 15;

    public void create(String challengeId, String userId, String newPassword) {
        var expiration = Instant.now().plus(CHANGE_PASSWORD_REQUEST_DURATION, ChronoUnit.MINUTES);
        var changePasswordInfo = ChangePasswordInfo.builder()
                .userId(userId)
                .challengeId(challengeId)
                .newPasswordHash(passwordEncoder.encode(newPassword))
                .expiresAt(expiration)
                .build();
        repository.save(changePasswordInfo);
    }

    public ChangePasswordInfo getValidPasswordInfo(String challengeId, String userId) {
        var changePasswordInfo = repository.getByChallengeIdAndUserId(challengeId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Change password request do not match with request: " + challengeId));
        validate(changePasswordInfo);
        return changePasswordInfo;
    }

    private void validate(ChangePasswordInfo changePasswordInfo) {
        if (changePasswordInfo.isExpired()) {
            throw new IllegalArgumentException("Change password request has expired");
        }
        if (changePasswordInfo.isCompleted()) {
            throw new IllegalArgumentException("change password request has already completed");
        }
    }
}
