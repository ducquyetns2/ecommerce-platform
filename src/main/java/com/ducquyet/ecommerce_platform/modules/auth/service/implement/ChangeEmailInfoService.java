package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.entity.ChangeEmailInfo;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ChangeEmailStatus;
import com.ducquyet.ecommerce_platform.modules.auth.repository.ChangeEmailInfoRepository;
import com.ducquyet.ecommerce_platform.modules.user.dto.request.ChangeEmailRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class ChangeEmailInfoService {
    private final ChangeEmailInfoRepository repository;
    private static final int CHANGE_EMAIL_REQUEST_DURATION = 15;


    public void create(String challengeId, String userId, String newEmail) {
        var expiration = Instant.now().plus(CHANGE_EMAIL_REQUEST_DURATION, ChronoUnit.MINUTES);
        var changeEmailInfo = ChangeEmailInfo.builder()
                .userId(userId)
                .challengeId(challengeId)
                .newEmail(newEmail)
                .status(ChangeEmailStatus.PENDING_CURRENT_EMAIL)
                .expiresAt(expiration)
                .build();
        repository.save(changeEmailInfo);
    }

    public ChangeEmailInfo getValidEmailInfo(String challengeId, String userId, ChangeEmailStatus status) {
        var emailInfo = repository.searchEmailInfo(challengeId, userId, status)
                .orElseThrow(() -> new IllegalArgumentException("Change email request do not match with request: " + challengeId));
        validate(emailInfo);
        return emailInfo;
    }

    private void validate(ChangeEmailInfo emailInfo) {
        if (emailInfo.isExpired()) {
            throw new IllegalArgumentException("Change email request has expired");
        }
    }
}
