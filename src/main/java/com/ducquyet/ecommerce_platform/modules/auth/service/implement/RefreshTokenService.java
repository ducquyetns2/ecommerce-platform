package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.infrustructure.DigestService;
import com.ducquyet.ecommerce_platform.infrustructure.TokenGenerator;
import com.ducquyet.ecommerce_platform.modules.auth.config.TokenProperties;
import com.ducquyet.ecommerce_platform.modules.auth.entity.RefreshToken;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.TokenNotValidException;
import com.ducquyet.ecommerce_platform.modules.auth.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final TokenGenerator tokenGenerator;
    private final DigestService digestService;
    private final TokenProperties tokenProperties;
    private final RefreshTokenRepository refreshTokenRepository;

    public String create(String userId) {
        String refreshToken = tokenGenerator.generateSecureToken();
        var expiration = Instant.now().plus(
                tokenProperties.refreshTokenExpiration(), ChronoUnit.DAYS
        );
        var refreshEntity = RefreshToken.builder()
                .tokenHash(digestService.hash(refreshToken))
                .userId(userId)
                .expiresAt(expiration)
                .build();
        refreshTokenRepository.save(refreshEntity);
        return refreshToken;
    }

    public RefreshToken getValidToken(String rawToken) {
        var tokenHash = digestService.hash(rawToken);
        var refreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new TokenNotValidException("token is not valid"));
        if (refreshToken.isExpired() || refreshToken.isRevoked()) {
            throw new TokenNotValidException("Token is not valid");
        }
        return refreshToken;
    }

    @Transactional
    public String rotate(RefreshToken refreshToken) {
        int revoked = refreshTokenRepository.revokeIfActive(refreshToken.getId(), Instant.now());
        if (revoked != 1) {
            throw new TokenNotValidException("Token is not valid");
        }
        return this.create(refreshToken.getUserId());
    }
    @Transactional
    public void revokeToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return;
        }
        refreshTokenRepository.revokeByTokenHash(digestService.hash(rawToken));
    }

    @Transactional
    public void revokeAllToken(String userId) {
        refreshTokenRepository.revokeAllToken(userId);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeAllTokenInNewTransaction(String userId) {
        refreshTokenRepository.revokeAllToken(userId);
    }

    @Transactional
    public int deleteExpiredOrRevokedBatch(int batchSize,int retentionDays) {
        Instant cutoff = Instant.now().minus(retentionDays, ChronoUnit.DAYS);
        return refreshTokenRepository.deleteExpiredOrRevokedBatch(batchSize,retentionDays,cutoff);
    }
}
