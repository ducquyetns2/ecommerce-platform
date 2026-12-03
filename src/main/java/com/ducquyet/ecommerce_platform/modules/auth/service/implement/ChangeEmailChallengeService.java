package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.entity.ChangeEmailChallenge;
import com.ducquyet.ecommerce_platform.modules.auth.entity.ResendWindow;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ChangeEmailStatus;
import com.ducquyet.ecommerce_platform.modules.auth.repository.ChangeEmailChallengeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChangeEmailChallengeService {
    private final ChangeEmailChallengeRepository repository;
    private final OpaqueProperties opaqueProperties;

    public void create(String challengeId, String userId, String newEmail) {
        Instant now = Instant.now();
        var expiration = now.plus(opaqueProperties.credentialChallengeTtlMinutes(), java.time.temporal.ChronoUnit.MINUTES);
        var changeEmailInfo = ChangeEmailChallenge.builder()
                .userId(userId)
                .challengeId(challengeId)
                .newEmail(newEmail)
                .status(ChangeEmailStatus.PENDING_CURRENT_EMAIL)
                .expiresAt(expiration)
                .resendWindow(ResendWindow.initial(now))
                .build();
        repository.save(changeEmailInfo);
    }

    public ChangeEmailChallenge getValidEmailInfo(String challengeId, String userId, ChangeEmailStatus status) {
        var emailInfo = repository.searchEmailInfo(challengeId, userId, status)
                .orElseThrow(() -> new IllegalArgumentException("Change email request do not match with request: " + challengeId));
        validate(emailInfo);
        return emailInfo;
    }

    public ChangeEmailChallenge getValidEmailInfoForUpdate(String challengeId, String userId, ChangeEmailStatus status) {
        var emailInfo = repository.searchEmailInfoForUpdate(challengeId, userId, status)
                .orElseThrow(() -> new IllegalArgumentException("Change email request is not active"));
        validate(emailInfo);
        return emailInfo;
    }

    public void revokeOpenRequests(String userId) {
        repository.revokeOpenRequests(userId, List.of(ChangeEmailStatus.PENDING_CURRENT_EMAIL,ChangeEmailStatus.PENDING_NEW_EMAIL));
    }

    private void validate(ChangeEmailChallenge emailInfo) {
        if (emailInfo.isExpired()) {
            throw new IllegalArgumentException("Change email request has expired");
        }
    }
}
