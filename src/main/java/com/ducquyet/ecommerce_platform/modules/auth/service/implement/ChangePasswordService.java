package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.PasswordChangedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxWriter;
import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ChangePasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.entity.UserCredential;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.error.AuthErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChangePasswordService {
    private final UserCredentialService userCredentialService;
    private final ChangePasswordChallengeService changePasswordChallengeService;
    private final PasswordEncoder passwordEncoder;
    private final OtpCodeService otpCodeService;
    private final OutboxWriter outboxWriter;
    private final OpaqueProperties opaqueProperties;

    @Transactional
    public ChallengeCodeResponse change(ChangePasswordRequest request, String userId) {
        var user = userCredentialService.getUserByUserIdForUpdate(userId);
        requireActive(user.getStatus());
        validatePassword(request, user);

        changePasswordChallengeService.revokeOpenRequests(userId);
        String challengeId = UUID.randomUUID().toString();
        String code = otpCodeService.create(challengeId, userId, OtpPurpose.CHANGE_PASSWORD);
        changePasswordChallengeService.create(challengeId, userId, request.newPassword());
        publishOtp(userId, user.getEmail(), code);
        return new ChallengeCodeResponse(challengeId);
    }

    private void validatePassword(ChangePasswordRequest request, UserCredential user) {
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new BadCredentialsException("Password is incorrect");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new BadCredentialsException("New password must differ from the current password");
        }
    }

    @Transactional
    public void confirm(VerifyCodeRequest request, String userId) {
        var user = userCredentialService.getUserByUserIdForUpdate(userId);
        var info = changePasswordChallengeService.getValidPasswordInfoForUpdate(request.challengeId(), userId);
        otpCodeService.consumeValidCode(request.challengeId(), userId, request.code(), OtpPurpose.CHANGE_PASSWORD);
        info.markCompleted();
        userCredentialService.updatePasswordAndRevokeSessions(user.getUserId(), info.getNewPasswordHash());
        otpCodeService.revokeAll(request.challengeId(), OtpPurpose.CHANGE_PASSWORD);
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.password_changed",
                new PasswordChangedEvent(eventId, user.getEmail()));
    }

    @Transactional
    public void resendOtp(ResendCodeRequest request, String userId) {
        var user = userCredentialService.getUserByUserIdForUpdate(userId);
        requireActive(user.getStatus());
        var info = changePasswordChallengeService.getValidPasswordInfoForUpdate(request.challengeId(), userId);
        Instant now = Instant.now();
        if (!info.canResend(now,
                opaqueProperties.resendCooldownSeconds(),
                opaqueProperties.resendWindowSeconds(),
                opaqueProperties.maxResends())) {
            throw new BusinessException(AuthErrorCode.VERIFICATION_RESEND_LIMITED,
                    "Please wait before requesting another verification code");
        }

        String newOtpCode = otpCodeService.rotate(request.challengeId(), userId, OtpPurpose.CHANGE_PASSWORD);
        info.recordResend(now, opaqueProperties.resendWindowSeconds());
        publishOtp(userId, user.getEmail(), newOtpCode);
    }

    private void publishOtp(String userId, String email, String code) {
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId, userId, email, code));
    }

    private void requireActive(UserStatus status) {
        if (status != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is not eligible for this operation");
        }
    }
}
