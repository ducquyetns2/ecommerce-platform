package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import com.ducquyet.ecommerce_platform.event_contract.auth.EmailChangedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxWriter;
import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.entity.ResendWindow;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ChangeEmailStatus;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.error.AuthErrorCode;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.EmailAlreadyExistException;
import com.ducquyet.ecommerce_platform.modules.user.dto.request.ChangeEmailRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChangeEmailService {
    private final UserCredentialService userCredentialService;
    private final ChangeEmailChallengeService changeEmailChallengeService;
    private final OtpCodeService otpCodeService;
    private final OpaqueProperties opaqueProperties;
    private final OutboxWriter outboxWriter;

    @Transactional
    public ChallengeCodeResponse change(ChangeEmailRequest request, String userId) {
        var user = userCredentialService.getUserByUserIdForUpdate(userId);
        requireActive(user.getStatus());
        String newEmail = request.newEmail().value();
        validateEmail(user.getEmail(), newEmail);

        changeEmailChallengeService.revokeOpenRequests(userId);
        String challengeId = UUID.randomUUID().toString();
        String code = otpCodeService.create(challengeId, userId, OtpPurpose.CHANGE_EMAIL_CURRENT);
        changeEmailChallengeService.create(challengeId, userId, newEmail);
        publishOtp(userId, user.getEmail(), code);
        return new ChallengeCodeResponse(challengeId);
    }

    private void validateEmail(String currentEmail, String newEmail) {
        if (currentEmail.equals(newEmail)) {
            throw new IllegalArgumentException("New email must differ from the current email");
        }
        if (userCredentialService.existsByEmail(newEmail)) {
            throw new EmailAlreadyExistException(newEmail);
        }
    }

    @Transactional
    public void confirmCurrentEmail(VerifyCodeRequest request, String userId) {
        var user = userCredentialService.getUserByUserIdForUpdate(userId);
        requireActive(user.getStatus());
        var info = changeEmailChallengeService.getValidEmailInfoForUpdate(
                request.challengeId(), userId, ChangeEmailStatus.PENDING_CURRENT_EMAIL);
        otpCodeService.consumeValidCode(request.challengeId(), userId, request.code(), OtpPurpose.CHANGE_EMAIL_CURRENT);
        Instant now = Instant.now();
        info.setStatus(ChangeEmailStatus.PENDING_NEW_EMAIL);
        info.setExpiresAt(now.plus(opaqueProperties.credentialChallengeTtlMinutes(), ChronoUnit.MINUTES));
        info.setResendWindow(ResendWindow.initial(now));
        otpCodeService.revokeAll(request.challengeId(), OtpPurpose.CHANGE_EMAIL_CURRENT);

        String code = otpCodeService.create(request.challengeId(), userId, OtpPurpose.CHANGE_EMAIL_NEW);
        publishOtp(userId, info.getNewEmail(), code);
    }

    @Transactional
    public void resendOtpWithCurrentEmail(ResendCodeRequest request, String userId) {
        var user = userCredentialService.getUserByUserIdForUpdate(userId);
        requireActive(user.getStatus());
        var info = changeEmailChallengeService.getValidEmailInfoForUpdate(
                request.challengeId(), userId, ChangeEmailStatus.PENDING_CURRENT_EMAIL);
        Instant now = Instant.now();
        ensureCanResend(info.canResend(now, opaqueProperties.resendCooldownSeconds(),
                opaqueProperties.resendWindowSeconds(), opaqueProperties.maxResends()));

        String code = otpCodeService.rotate(request.challengeId(), userId, OtpPurpose.CHANGE_EMAIL_CURRENT);
        info.recordResend(now, opaqueProperties.resendWindowSeconds());
        publishOtp(userId, user.getEmail(), code);
    }

    @Transactional
    public void confirmNewEmail(VerifyCodeRequest request, String userId) {
        var user = userCredentialService.getUserByUserIdForUpdate(userId);
        requireActive(user.getStatus());
        var info = changeEmailChallengeService.getValidEmailInfoForUpdate(
                request.challengeId(), userId, ChangeEmailStatus.PENDING_NEW_EMAIL);
        if (userCredentialService.existsByEmail(info.getNewEmail())) {
            throw new EmailAlreadyExistException(info.getNewEmail());
        }
        otpCodeService.consumeValidCode(request.challengeId(), userId, request.code(), OtpPurpose.CHANGE_EMAIL_NEW);

        String oldEmail = user.getEmail();
        userCredentialService.updateEmail(userId, info.getNewEmail());
        info.setStatus(ChangeEmailStatus.COMPLETED);
        otpCodeService.revokeAll(request.challengeId(), OtpPurpose.CHANGE_EMAIL_NEW);
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_changed",
                new EmailChangedEvent(eventId, info.getNewEmail(), oldEmail));
    }

    @Transactional
    public void resendOtpWithNewEmail(ResendCodeRequest request, String userId) {
        var user = userCredentialService.getUserByUserIdForUpdate(userId);
        requireActive(user.getStatus());
        var info = changeEmailChallengeService.getValidEmailInfoForUpdate(
                request.challengeId(), userId, ChangeEmailStatus.PENDING_NEW_EMAIL);
        Instant now = Instant.now();
        ensureCanResend(info.canResend(now, opaqueProperties.resendCooldownSeconds(),
                opaqueProperties.resendWindowSeconds(), opaqueProperties.maxResends()));

        String code = otpCodeService.rotate(request.challengeId(), userId, OtpPurpose.CHANGE_EMAIL_NEW);
        info.recordResend(now, opaqueProperties.resendWindowSeconds());
        publishOtp(userId, info.getNewEmail(), code);
    }

    private void publishOtp(String userId, String email, String code) {
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId, userId, email, code));
    }

    private void ensureCanResend(boolean canResend) {
        if (!canResend) {
            throw new BusinessException(AuthErrorCode.VERIFICATION_RESEND_LIMITED,
                    "Please wait before requesting another verification code");
        }
    }

    private void requireActive(UserStatus status) {
        if (status != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is not eligible for this operation");
        }
    }
}
