package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.event_contract.auth.EmailChangedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.entity.UserCredential;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ChangeEmailStatus;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.EmailAlreadyExistException;
import com.ducquyet.ecommerce_platform.modules.user.dto.request.ChangeEmailRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ChangeEmailService {
    private final UserCredentialService userCredentialService;
    private final ChangeEmailInfoService changeEmailInfoService;
    private final OtpCodeService otpCodeService;
    private final ApplicationEventPublisher publisher;
    @Value("${opaque.otp-expiration}")
    private Long OTP_EXPIRATION;

    @Transactional
    public ChallengeCodeResponse change(ChangeEmailRequest request, String userId) {
        var newEmail = request.newEmail().value();
        var user = userCredentialService.getUserByUserId(userId);
        validateEmail(user.getEmail(), newEmail);
        String challengeId = UUID.randomUUID().toString();
        String code = otpCodeService.create(challengeId, user.getUserId(), OtpPurpose.CHANGE_EMAIL_CURRENT);
        changeEmailInfoService.create(challengeId, user.getUserId(), newEmail);
        publisher.publishEvent(new EmailVerificationRequestedEvent(user.getUserId(), user.getEmail(), code));
        return new ChallengeCodeResponse(challengeId);
    }

    private void validateEmail(String currentEmail, String newEmail) {
        if (currentEmail.equals(newEmail)) {
            throw new BadCredentialsException("The new password must not be the same as the current password");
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
        changePasswordInfo.setExpiresAt(Instant.now().plus(OTP_EXPIRATION, ChronoUnit.MINUTES));
        var newOtpCode = otpCodeService.create(request.challengeId(), changePasswordInfo.getUserId(),
                OtpPurpose.CHANGE_EMAIL_NEW);
        publisher.publishEvent(new EmailVerificationRequestedEvent(otpCode.getUserId(),
                changePasswordInfo.getNewEmail(), newOtpCode));
    }

    @Transactional
    public void resendOtpWithCurrentEmail(ResendCodeRequest request, String userId) {
        var newOtpCode = otpCodeService.rotate(request.challengeId(), userId,
                OtpPurpose.CHANGE_EMAIL_CURRENT);
        var currentEmail = userCredentialService.getEmailByUserId(userId);
        publisher.publishEvent(new EmailVerificationRequestedEvent(userId, currentEmail, newOtpCode));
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
        publisher.publishEvent(new EmailChangedEvent(changePasswordInfo.getNewEmail()));
    }

    @Transactional
    public void resendOtpWithNewEmail(ResendCodeRequest request, String userId) {
        var newOtpCode = otpCodeService.rotate(request.challengeId(), userId,
                OtpPurpose.CHANGE_EMAIL_NEW);
        var changePasswordInfo = changeEmailInfoService.getValidEmailInfo(
                request.challengeId(), userId, ChangeEmailStatus.PENDING_NEW_EMAIL);
        publisher.publishEvent(new EmailVerificationRequestedEvent(userId,
                changePasswordInfo.getNewEmail(), newOtpCode));
    }
}
