package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.PasswordChangedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxWriter;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ChangePasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.entity.UserCredential;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChangePasswordService {
    private final UserCredentialService userCredentialService;
    private final ChangePasswordInfoService changePasswordInfoService;
    private final PasswordEncoder passwordEncoder;
    private final OtpCodeService otpCodeService;
    private final OutboxWriter outboxWriter;

    @Transactional
    public ChallengeCodeResponse change(ChangePasswordRequest request, String userId) {
        var user = userCredentialService.getUserByUserId(userId);
        validatePassword(request, user);
        String challengeId = UUID.randomUUID().toString();
        String code = otpCodeService.create(challengeId, userId, OtpPurpose.CHANGE_PASSWORD);
        changePasswordInfoService.create(challengeId, user.getUserId(), request.newPassword());
        // Save outbox event
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId, userId, user.getEmail(), code));
        return new ChallengeCodeResponse(challengeId);
    }

    private void validatePassword(ChangePasswordRequest request, UserCredential user) {
        if (request.currentPassword().equals(request.newPassword())) {
            throw new BadCredentialsException("The new password must not be the same as the current password");
        }
        if (!passwordEncoder.matches(
                request.currentPassword(),
                user.getPassword()
        )) {
            throw new BadCredentialsException("Password is incorrect");
        }
    }

    @Transactional
    public void confirm(VerifyCodeRequest request) {
        var otpCode = otpCodeService.getValidCode(request.challengeId(), request.code(), OtpPurpose.CHANGE_PASSWORD);
        otpCode.markUsed();
        var changePasswordInfo = changePasswordInfoService.getValidPasswordInfo(request.challengeId(), otpCode.getUserId());
        changePasswordInfo.markCompleted();
        // set new password
        var user = userCredentialService.getUserByUserId(otpCode.getUserId());
        user.setPassword(changePasswordInfo.getNewPasswordHash());
        // Save outbox event
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", user.getUserId(), "auth.password_changed",
                new PasswordChangedEvent(eventId, user.getEmail())
        );
    }

    @Transactional
    public void resendOtp(ResendCodeRequest request, String userId) {
        String newOtpCode = otpCodeService.rotate(request.challengeId(), userId, OtpPurpose.CHANGE_PASSWORD);
        var email = userCredentialService.getEmailByUserId(userId);
        // Save outbox event
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId, userId, email, newOtpCode));
    }
}
