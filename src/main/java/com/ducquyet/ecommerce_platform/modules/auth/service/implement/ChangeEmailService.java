package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.event_contract.auth.EmailChangedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxWriter;
import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ChangeEmailStatus;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.EmailAlreadyExistException;
import com.ducquyet.ecommerce_platform.modules.user.dto.request.ChangeEmailRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChangeEmailService {
    private final UserCredentialService userCredentialService;
    private final ChangeEmailInfoService changeEmailInfoService;
    private final OtpCodeService otpCodeService;
    private final OpaqueProperties opaqueProperties;
    private final OutboxWriter outboxWriter;

    @Transactional
    public ChallengeCodeResponse change(ChangeEmailRequest request, String userId) {
        var newEmail = request.newEmail().value();
        var user = userCredentialService.getUserByUserId(userId);
        validateEmail(user.getEmail(), newEmail);

        String challengeId = UUID.randomUUID().toString();
        String code = otpCodeService.create(challengeId, user.getUserId(), OtpPurpose.CHANGE_EMAIL_CURRENT);
        changeEmailInfoService.create(challengeId, user.getUserId(), newEmail);

        // Save outbox event
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId, userId, user.getEmail(), code));

        return new ChallengeCodeResponse(challengeId);
    }

    private void validateEmail(String currentEmail, String newEmail) {
        if (currentEmail.equals(newEmail)) {
            throw new BadCredentialsException("The new email must not be the same as the current email");
        }
        if (userCredentialService.existsByEmail(newEmail)) {
            throw new EmailAlreadyExistException(newEmail);
        }
    }

    @Transactional
    public void confirmCurrentEmail(VerifyCodeRequest request) {
        var otpCode = otpCodeService.getValidCode(request.challengeId(), request.code(),
                OtpPurpose.CHANGE_EMAIL_CURRENT);
        otpCode.markUsed();

        var changePasswordInfo = changeEmailInfoService.getValidEmailInfo(
                request.challengeId(), otpCode.getUserId(), ChangeEmailStatus.PENDING_CURRENT_EMAIL);
        changePasswordInfo.setStatus(ChangeEmailStatus.PENDING_NEW_EMAIL);
        changePasswordInfo.setExpiresAt(Instant.now().plus(opaqueProperties.otpExpiration(), ChronoUnit.MINUTES));

        var newOtpCode = otpCodeService.create(request.challengeId(), changePasswordInfo.getUserId(),
                OtpPurpose.CHANGE_EMAIL_NEW);

        // Save outbox event
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", otpCode.getUserId(), "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId, otpCode.getUserId(), changePasswordInfo.getNewEmail(), newOtpCode));
    }

    @Transactional
    public void resendOtpWithCurrentEmail(ResendCodeRequest request, String userId) {
        var newOtpCode = otpCodeService.rotate(request.challengeId(), userId,
                OtpPurpose.CHANGE_EMAIL_CURRENT);
        var currentEmail = userCredentialService.getEmailByUserId(userId);
        // Save outbox event
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId, userId, currentEmail, newOtpCode));
    }

    @Transactional
    public void confirmNewEmail(VerifyCodeRequest request) {
        var otpCode = otpCodeService.getValidCode(request.challengeId(), request.code(),
                OtpPurpose.CHANGE_EMAIL_NEW);
        otpCode.markUsed();
        var changePasswordInfo = changeEmailInfoService.getValidEmailInfo(
                request.challengeId(), otpCode.getUserId(), ChangeEmailStatus.PENDING_NEW_EMAIL);
        changePasswordInfo.setStatus(ChangeEmailStatus.COMPLETED);
        // set new email
        var user = userCredentialService.getUserByUserId(otpCode.getUserId());
        user.setEmail(changePasswordInfo.getNewEmail());
        // Save outbox event
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", otpCode.getUserId(), "auth.email_changed",
                new EmailChangedEvent(eventId,changePasswordInfo.getNewEmail())
        );
    }

    @Transactional
    public void resendOtpWithNewEmail(ResendCodeRequest request, String userId) {
        var newOtpCode = otpCodeService.rotate(request.challengeId(), userId,
                OtpPurpose.CHANGE_EMAIL_NEW);
        var changePasswordInfo = changeEmailInfoService.getValidEmailInfo(
                request.challengeId(), userId, ChangeEmailStatus.PENDING_NEW_EMAIL);
        // Save outbox event
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId,userId,
                        changePasswordInfo.getNewEmail(), newOtpCode)
        );
    }
}
