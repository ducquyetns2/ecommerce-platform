package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.infrustructure.DigestService;
import com.ducquyet.ecommerce_platform.infrustructure.TokenGenerator;
import com.ducquyet.ecommerce_platform.modules.auth.entity.ResetPasswordInfo;
import com.ducquyet.ecommerce_platform.modules.auth.repository.ResetPasswordTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class ResetPasswordInfoService {
    private final ResetPasswordTokenRepository repository;
    private final TokenGenerator tokenGenerator;
    private final DigestService digestService;
    private static final int RESET_TOKEN_DURATION = 15;

    public String create(String challengeId, String userId) {
        var expiration = Instant.now().plus(RESET_TOKEN_DURATION, ChronoUnit.MINUTES);
        String token = tokenGenerator.generateSecureToken();
        var resetPasswordToken = ResetPasswordInfo.builder()
                .challengeId(challengeId)
                .userId(userId)
                .tokenHash(digestService.hash(token))
                .expiresAt(expiration)
                .build();
        repository.save(resetPasswordToken);
        return token;
    }

    public ResetPasswordInfo getValidToken(String challengeId, String rawToken) {
        var resetPasswordInfo = repository.findByChallengeIdAndTokenHash(challengeId, digestService.hash(rawToken))
                .orElseThrow(() -> new IllegalArgumentException("Reset password request do not match with request"
                        + " or reset password token invalid"));
        validate(resetPasswordInfo);
        return resetPasswordInfo;
    }

    private void validate(ResetPasswordInfo resetPasswordInfo) {
        if (resetPasswordInfo.isExpired()) {
            throw new IllegalArgumentException("Reset password token has expired");
        }
        if (resetPasswordInfo.isCompleted()) {
            throw new IllegalArgumentException("reset password request has already completed");
        }
    }
}
