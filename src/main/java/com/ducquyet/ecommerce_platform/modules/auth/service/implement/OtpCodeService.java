package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.infrustructure.DigestService;
import com.ducquyet.ecommerce_platform.infrustructure.TokenGenerator;
import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.entity.OtpCode;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.TokenNotValidException;
import com.ducquyet.ecommerce_platform.modules.auth.repository.OtpCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class OtpCodeService {
    private final OtpCodeRepository otpCodeRepository;
    private final TokenGenerator tokenGenerator;
    private final DigestService digestService;
    private final OpaqueProperties opaqueProperties;

    public String create(String challengeId, String userId, OtpPurpose purpose) {
        String code = tokenGenerator.generateOtp();
        var expiration = Instant.now().plus(opaqueProperties.otpExpirationMinutes(), ChronoUnit.MINUTES);
        var otpCode = OtpCode.builder()
                .challengeId(challengeId)
                .userId(userId)
                .expiresAt(expiration)
                .purpose(purpose)
                .hashCode(digestService.hash(code))
                .build();
        otpCodeRepository.save(otpCode);
        return code;
    }

    @Transactional(noRollbackFor = TokenNotValidException.class)
    public void consumeValidCode(String challengeId, String userId, String code, OtpPurpose purpose) {
        int updatedRows = otpCodeRepository.consumeValidCode(
                challengeId,
                userId,
                digestService.hash(code),
                purpose,
                Instant.now()
        );
        if (updatedRows != 1) {
            throw new TokenNotValidException("Verification code is not valid");
        }
    }

    @Transactional
    public void revokeAll(String challengeId, OtpPurpose purpose) {
        otpCodeRepository.revokeAllCode(challengeId, purpose);
    }

    @Transactional
    public String rotate(String challengeId, String userId, OtpPurpose purpose) {
        revokeAll(challengeId, purpose);
        return create(challengeId, userId, purpose);
    }
}
