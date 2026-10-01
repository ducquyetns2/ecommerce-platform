package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.PasswordChangedEvent;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ForgotPasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResetPasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ResetPasswordToken;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ForgotPasswordService {
    private final UserCredentialService userCredentialService;
    private final OtpCodeService otpCodeService;
    private final ResetPasswordInfoService resetPasswordInfoService;
    private final ApplicationEventPublisher publisher;
    private final PasswordEncoder passwordEncoder;

    public ChallengeCodeResponse request(ForgotPasswordRequest request) {
        String challengeId = UUID.randomUUID().toString();
        String email = request.email().value();
        var user = userCredentialService.getUserByEmail(email);
        var otpCode = otpCodeService.create(challengeId, user.getUserId(), OtpPurpose.FORGOT_PASSWORD);
        publisher.publishEvent(new EmailVerificationRequestedEvent(user.getUserId(), email, otpCode));
        return new ChallengeCodeResponse(challengeId);
    }

    public ResetPasswordToken confirm(VerifyCodeRequest request) {
        var otpCode = otpCodeService.getValidCode(request.challengeId(), request.code(), OtpPurpose.FORGOT_PASSWORD);
        otpCode.markUsed();
        var token = resetPasswordInfoService.create(request.challengeId(), otpCode.getUserId());
        return new ResetPasswordToken(token);
    }

    public void resetPassword(ResetPasswordRequest request) {
        var resetPasswordInfo = resetPasswordInfoService.getValidToken(request.challengeId(), request.resetToken());
        resetPasswordInfo.markCompleted();
        var user = userCredentialService.getUserByUserId(resetPasswordInfo.getUserId());
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        publisher.publishEvent(new PasswordChangedEvent(user.getEmail()));
    }

    public void resendOtp(ResendCodeRequest request) {
        var otpCode = otpCodeService.getFirstCode(request.challengeId(), OtpPurpose.VERIFY_EMAIL);
        String userId = otpCode.getUserId();
        var newOtpCode = otpCodeService.rotate(request.challengeId(), userId, OtpPurpose.FORGOT_PASSWORD);
        var email = userCredentialService.getEmailByUserId(userId);
        publisher.publishEvent(new EmailVerificationRequestedEvent(userId, email, newOtpCode));
    }
}
