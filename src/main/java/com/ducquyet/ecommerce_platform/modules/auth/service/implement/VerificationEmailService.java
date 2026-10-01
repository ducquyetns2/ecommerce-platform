package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.UserCreatedEvent;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VerificationEmailService {
    private final OtpCodeService otpCodeService;
    private final UserCredentialService userCredentialService;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public void verifyEmail(VerifyCodeRequest request) {
        var otpCode = otpCodeService.getValidCode(request.challengeId(), request.code(), OtpPurpose.VERIFY_EMAIL);
        otpCode.markUsed();
        var user = userCredentialService.getUserByUserId(otpCode.getUserId());
        user.activate();
        publisher.publishEvent(new UserCreatedEvent(user.getEmail()));
    }
    @Transactional
    public void resendOtp(ResendCodeRequest request) {
        var otpCode = otpCodeService.getFirstCode(request.challengeId(), OtpPurpose.VERIFY_EMAIL);
        String userId = otpCode.getUserId();
        String newOtpCode = otpCodeService.rotate(request.challengeId(), userId, OtpPurpose.VERIFY_EMAIL);
        var email= userCredentialService.getEmailByUserId(userId);
        publisher.publishEvent(new EmailVerificationRequestedEvent(userId, email, newOtpCode));
    }
}
