package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.infrustructure.DigestService;
import com.ducquyet.ecommerce_platform.infrustructure.TokenGenerator;
import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.entity.ResetPasswordChallenge;
import com.ducquyet.ecommerce_platform.modules.auth.repository.ResetPasswordChallengeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ResetPasswordChallengeService {
    private final ResetPasswordChallengeRepository repository;
    private final TokenGenerator tokenGenerator;
    private final DigestService digestService;
    private final OpaqueProperties opaqueProperties;

    public String create(String challengeId, String userId) {
        var expiration = Instant.now().plus(opaqueProperties.resetTokenTtlMinutes(), java.time.temporal.ChronoUnit.MINUTES);
        String token = tokenGenerator.generateSecureToken();
        var resetPasswordToken = ResetPasswordChallenge.builder()
                .challengeId(challengeId)
                .userId(userId)
                .tokenHash(digestService.hash(token))
                .expiresAt(expiration)
                .build();
        repository.save(resetPasswordToken);
        return token;
    }

    public ResetPasswordChallenge getValidToken(String challengeId, String rawToken) {
        var resetPasswordInfo = repository.findByChallengeIdAndTokenHash(challengeId, digestService.hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Reset password request do not match with request"
                        + " or reset password token invalid"));
        validate(resetPasswordInfo);
        return resetPasswordInfo;
    }

    public ResetPasswordChallenge getValidTokenForUpdate(String challengeId, String rawToken) {
        var resetPasswordInfo = repository.findByChallengeIdAndTokenHashForUpdate(challengeId, digestService.hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Reset password request or token is invalid"));
        validate(resetPasswordInfo);
        return resetPasswordInfo;
    }

    public void revokeOpenByUserId(String userId) {
        repository.revokeOpenByUserId(userId);
    }

    private void validate(ResetPasswordChallenge resetPasswordInfo) {
        if (resetPasswordInfo.isExpired()) {
            throw new IllegalArgumentException("Reset password token has expired");
        }
        if (resetPasswordInfo.isCompleted() || resetPasswordInfo.isRevoked()) {
            throw new IllegalArgumentException("reset password request has already completed");
        }
    }
}
