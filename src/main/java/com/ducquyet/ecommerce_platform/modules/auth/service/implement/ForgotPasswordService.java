package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.common.error.exceptions.UserNotFoundException;
import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.PasswordChangedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxWriter;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ForgotPasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResetPasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ResetPasswordToken;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ForgotPasswordService {
    private final UserCredentialService userCredentialService;
    private final OtpCodeService otpCodeService;
    private final ResetPasswordInfoService resetPasswordInfoService;
    private final PasswordEncoder passwordEncoder;
    private final OutboxWriter outboxWriter;

    @Transactional
    public ChallengeCodeResponse request(ForgotPasswordRequest request) {
        String challengeId = UUID.randomUUID().toString();
        String email = request.email().value();
        try {
            var user = userCredentialService.getUserByEmail(email);
            var otpCode = otpCodeService.create(challengeId, user.getUserId(), OtpPurpose.FORGOT_PASSWORD);
            // Save outbox event
            String eventId = UUID.randomUUID().toString();
            outboxWriter.save(eventId, "AUTH", user.getUserId(), "auth.email_verification_requested",
                    new EmailVerificationRequestedEvent(eventId, user.getUserId(), email, otpCode));
        } catch (UserNotFoundException ex) {
            return new ChallengeCodeResponse(challengeId);
        }
        return new ChallengeCodeResponse(challengeId);
    }

    @Transactional
    public ResetPasswordToken confirm(VerifyCodeRequest request) {
        var otpCode = otpCodeService.getValidCode(request.challengeId(), request.code(), OtpPurpose.FORGOT_PASSWORD);
        otpCode.markUsed();
        var token = resetPasswordInfoService.create(request.challengeId(), otpCode.getUserId());
        return new ResetPasswordToken(token);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        var resetPasswordInfo = resetPasswordInfoService.getValidToken(request.challengeId(), request.resetToken());
        resetPasswordInfo.markCompleted();
        var user = userCredentialService.getUserByUserId(resetPasswordInfo.getUserId());
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        // Save outbox event
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", user.getUserId(), "auth.password_changed",
                new PasswordChangedEvent(eventId, user.getEmail())
        );
    }

    @Transactional
    public void resendOtp(ResendCodeRequest request) {
        var otpCode = otpCodeService.getFirstCode(request.challengeId(), OtpPurpose.FORGOT_PASSWORD);
        String userId = otpCode.getUserId();
        var newOtpCode = otpCodeService.rotate(request.challengeId(), userId, OtpPurpose.FORGOT_PASSWORD);
        var email = userCredentialService.getEmailByUserId(userId);
        // Save outbox event
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId, userId, email, newOtpCode));
    }
}
