package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.UserCreatedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxWriter;
import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.error.AuthErrorCode;
import com.ducquyet.ecommerce_platform.modules.auth.repository.EmailVerificationChallengeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VerificationEmailService {
    private final OtpCodeService otpCodeService;
    private final UserCredentialService userCredentialService;
    private final OutboxWriter outboxWriter;
    private final EmailVerificationChallengeRepository challengeRepository;
    private final OpaqueProperties opaqueProperties;

    @Transactional
    public void verifyEmail(VerifyCodeRequest request) {
        var challenge = challengeRepository.findByChallengeIdForUpdate(request.challengeId())
                .orElseThrow(() -> new BusinessException(AuthErrorCode.VERIFICATION_CHALLENGE_INVALID, "Verification challenge is invalid"));
        if (challenge.isVerified()) {
            return;
        }

        Instant now = Instant.now();
        if (!challenge.isPendingAt(now)) {
            throw new BusinessException(AuthErrorCode.VERIFICATION_CHALLENGE_CLOSED, "Verification challenge is no longer active");
        }

        var user = userCredentialService.getUserByUserIdForUpdate(challenge.getUserId());
        if (user.getStatus() == UserStatus.ACTIVE) {
            challenge.markVerified(now);
            otpCodeService.revokeAll(challenge.getChallengeId(), OtpPurpose.VERIFY_EMAIL);
            return;
        }
        if (user.getStatus() != UserStatus.PENDING) {
            throw new BusinessException(AuthErrorCode.VERIFICATION_CHALLENGE_CLOSED, "Verification challenge is no longer active");
        }
        otpCodeService.consumeValidCode(
                challenge.getChallengeId(), challenge.getUserId(), request.code(), OtpPurpose.VERIFY_EMAIL);

        user.activate();
        challenge.markVerified(now);
        otpCodeService.revokeAll(challenge.getChallengeId(), OtpPurpose.VERIFY_EMAIL);
        String eventId = UUID.nameUUIDFromBytes(("auth.user_created:" + challenge.getUserId()).getBytes(StandardCharsets.UTF_8)).toString();
        outboxWriter.save(eventId, "AUTH", challenge.getUserId(), "auth.user_created",
                new UserCreatedEvent(eventId, user.getEmail()));
    }

    @Transactional
    public void resendOtp(ResendCodeRequest request) {
        var challenge = challengeRepository.findByChallengeIdForUpdate(request.challengeId())
                .orElseThrow(() -> new BusinessException(AuthErrorCode.VERIFICATION_CHALLENGE_INVALID, "Verification challenge is invalid"));
        if (challenge.isVerified()) {
            return;
        }

        Instant now = Instant.now();
        if (!challenge.isPendingAt(now)) {
            throw new BusinessException(AuthErrorCode.VERIFICATION_CHALLENGE_CLOSED, "Verification challenge is no longer active");
        }
        var user = userCredentialService.getUserByUserIdForUpdate(challenge.getUserId());
        if (user.getStatus() == UserStatus.ACTIVE) {
            challenge.markVerified(now);
            otpCodeService.revokeAll(challenge.getChallengeId(), OtpPurpose.VERIFY_EMAIL);
            return;
        }
        if (user.getStatus() != UserStatus.PENDING) {
            throw new BusinessException(AuthErrorCode.VERIFICATION_CHALLENGE_CLOSED, "Verification challenge is no longer active");
        }
        if (!challenge.canResendAt(now, opaqueProperties.resendCooldownSeconds(),
                opaqueProperties.resendWindowSeconds(), opaqueProperties.maxResends())) {
            throw new BusinessException(AuthErrorCode.VERIFICATION_RESEND_LIMITED, "Please wait before requesting another verification code");
        }

        String userId = challenge.getUserId();
        challenge.recordResend(now, opaqueProperties.resendWindowSeconds());
        String newOtpCode = otpCodeService.rotate(challenge.getChallengeId(), userId, OtpPurpose.VERIFY_EMAIL);
        var email = userCredentialService.getEmailByUserId(userId);
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId, userId, email, newOtpCode));
    }
}
