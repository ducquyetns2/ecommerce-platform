package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.infrustructure.DigestService;
import com.ducquyet.ecommerce_platform.infrustructure.TokenGenerator;
import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.entity.RefreshToken;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.TokenNotValidException;
import com.ducquyet.ecommerce_platform.modules.auth.repository.RefreshTokenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final TokenGenerator tokenGenerator;
    private final DigestService digestService;
    private final OpaqueProperties opaqueProperties;
    private final RefreshTokenRepository refreshTokenRepository;

    public String create(String userId) {
        String refreshToken = tokenGenerator.generateSecureToken();
        var expiration = Instant.now().plus(
                opaqueProperties.refreshTokenExpiration(), ChronoUnit.DAYS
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
        refreshToken.revoke();
        return this.create(refreshToken.getUserId());
    }
    @Transactional
    public void revokeToken(String rawToken, String userId) {
        var refreshToken= getValidToken(rawToken);
        refreshToken.revoke();
    }

    public void revokeAllToken(String userId) {
        refreshTokenRepository.revokeAllToken(userId);
    }
}
