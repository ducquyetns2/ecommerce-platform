package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.infrustructure.DigestService;
import com.ducquyet.ecommerce_platform.infrustructure.TokenGenerator;
import com.ducquyet.ecommerce_platform.modules.auth.entity.OtpCode;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.TokenNotValidException;
import com.ducquyet.ecommerce_platform.modules.auth.repository.OtpCodeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class OtpCodeService {
    private final OtpCodeRepository otpCodeRepository;
    private final TokenGenerator tokenGenerator;
    private final DigestService digestService;
    @Value("${opaque.otp-expiration}")
    private Long OTP_EXPIRATION;

    public String create(String challengeId, String userId, OtpPurpose purpose) {
        String code = tokenGenerator.generateOtp();
        var expiration = Instant.now().plus(OTP_EXPIRATION, ChronoUnit.MINUTES);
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

    private void validate(OtpCode otpCode, String code) {
        if (otpCode.isRevoked()) {
            throw new IllegalArgumentException(code + " is revoked");
        }
        if (otpCode.isUsed()) {
            throw new IllegalArgumentException(code + " is used");
        }
        if (otpCode.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException(code + " is expired");
        }
    }

    public OtpCode getValidCode(String challengeId, String code, OtpPurpose purpose) {
        var optCode = otpCodeRepository.searchOtpCode(challengeId, digestService.hash(code), purpose)
                .orElseThrow(() -> new TokenNotValidException(code + " is not valid"));
        validate(optCode, code);
        return optCode;
    }

    public OtpCode getFirstCode(String challengeId, OtpPurpose purpose) {
        return otpCodeRepository.findFirstByChallengeIdAndPurpose(challengeId, purpose)
                .orElseThrow(() -> new IllegalArgumentException("Request do not match with id: " + challengeId));
    }

    public void revokeAll(String challengeId, OtpPurpose purpose) {
        otpCodeRepository.revokeAllCode(challengeId, purpose);
    }

    @Transactional
    public String rotate(String challengeId, String userId, OtpPurpose purpose) {
        revokeAll(challengeId, purpose);
        return create(challengeId, userId, purpose);
    }
}
