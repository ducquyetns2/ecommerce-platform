package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.common.error.exceptions.UserNotFoundException;
import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.event_contract.auth.PasswordChangedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.RateLimitService;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxWriter;
import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ForgotPasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResetPasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ResetPasswordToken;
import com.ducquyet.ecommerce_platform.modules.auth.entity.ForgotPasswordChallenge;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.ForgotPasswordStatus;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.error.AuthErrorCode;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.TokenNotValidException;
import com.ducquyet.ecommerce_platform.modules.auth.repository.ForgotPasswordChallengeRepository;
import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ForgotPasswordService {
    private final UserCredentialService userCredentialService;
    private final OtpCodeService otpCodeService;
    private final ResetPasswordChallengeService resetPasswordChallengeService;
    private final PasswordEncoder passwordEncoder;
    private final OutboxWriter outboxWriter;
    private final ForgotPasswordChallengeRepository challengeRepository;
    private final RateLimitService rateLimitService;
    private final OpaqueProperties opaqueProperties;

    @Transactional
    public ChallengeCodeResponse request(ForgotPasswordRequest request) {
        String challengeId = UUID.randomUUID().toString();
        String email = request.email().value();
        try {
            var user = userCredentialService.getUserByEmailForUpdate(email);
            if (!user.isActive()) {
                return new ChallengeCodeResponse(challengeId);
            }
            if (!rateLimitService.tryAcquire("auth.forgot-password:user:" + user.getUserId(),
                    opaqueProperties.maxResends(), Duration.ofHours(1))) {
                throw new BusinessException(AuthErrorCode.FORGOT_PASSWORD_RESEND_LIMITED,
                        "Please wait before requesting another forgot password request");
            }

            challengeRepository.updateStatusForUser(user.getUserId(),
                    List.of(ForgotPasswordStatus.PENDING_OTP, ForgotPasswordStatus.RESET_TOKEN_ISSUED),
                    ForgotPasswordStatus.REVOKED);
            resetPasswordChallengeService.revokeOpenByUserId(user.getUserId());

            Instant now = Instant.now();
            var challenge = ForgotPasswordChallenge.start(
                    challengeId,
                    user.getUserId(),
                    now,
                    now.plus(opaqueProperties.challengeTtlHours(), ChronoUnit.HOURS)
            );
            challengeRepository.save(challenge);
            String code = otpCodeService.create(challengeId, user.getUserId(), OtpPurpose.FORGOT_PASSWORD);
            publishOtp(user.getUserId(), email, code);
        } catch (UserNotFoundException ignored) {
            // Keep the response indistinguishable from an unknown or ineligible account.
        }
        return new ChallengeCodeResponse(challengeId);
    }

    @Transactional
    public ResetPasswordToken confirm(VerifyCodeRequest request) {
        var candidate = challengeRepository.findByChallengeId(request.challengeId())
                .orElseThrow(() -> new TokenNotValidException("Password recovery request is not valid"));
        var user = userCredentialService.getUserByUserIdForUpdate(candidate.getUserId());
        var challenge = challengeRepository.findByChallengeIdForUpdate(request.challengeId())
                .orElseThrow(() -> new TokenNotValidException("Password recovery request is not valid"));
        requirePendingOtp(challenge);
        requireActive(user.getStatus());
        otpCodeService.consumeValidCode(request.challengeId(), user.getUserId(), request.code(), OtpPurpose.FORGOT_PASSWORD);
        String token = resetPasswordChallengeService.create(request.challengeId(), user.getUserId());
        challenge.markResetTokenIssued();
        otpCodeService.revokeAll(request.challengeId(), OtpPurpose.FORGOT_PASSWORD);
        return new ResetPasswordToken(token);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        var candidate = challengeRepository.findByChallengeId(request.challengeId())
                .orElseThrow(() -> new IllegalArgumentException("Password reset request is not valid"));
        var user = userCredentialService.getUserByUserIdForUpdate(candidate.getUserId());
        var challenge = challengeRepository.findByChallengeIdForUpdate(request.challengeId())
                .orElseThrow(() -> new IllegalArgumentException("Password reset request is not valid"));
        requireActive(user.getStatus());
        if (challenge.getStatus() != ForgotPasswordStatus.RESET_TOKEN_ISSUED || challenge.isExpiredAt(Instant.now())) {
            throw new IllegalArgumentException("Password reset request is no longer active");
        }

        var resetInfo = resetPasswordChallengeService.getValidTokenForUpdate(request.challengeId(), request.resetToken());
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new IllegalArgumentException("New password must differ from the current password");
        }

        resetInfo.markCompleted();
        challenge.markCompleted();
        userCredentialService.updatePasswordAndRevokeSessions(user.getUserId(), passwordEncoder.encode(request.newPassword()));
        challengeRepository.updateStatusForUser(user.getUserId(),
                List.of(ForgotPasswordStatus.PENDING_OTP, ForgotPasswordStatus.RESET_TOKEN_ISSUED),
                ForgotPasswordStatus.REVOKED);
        resetPasswordChallengeService.revokeOpenByUserId(user.getUserId());
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", user.getUserId(), "auth.password_changed",
                new PasswordChangedEvent(eventId, user.getEmail()));
    }

    @Transactional
    public void resendOtp(ResendCodeRequest request) {
        var challenge = challengeRepository.findByChallengeIdForUpdate(request.challengeId())
                .orElseThrow(() -> new TokenNotValidException("Password recovery request is not valid"));
        var user = userCredentialService.getUserByUserIdForUpdate(challenge.getUserId());
        requirePendingOtp(challenge);
        requireActive(user.getStatus());

        Instant now = Instant.now();
        if (!challenge.canResend(now, opaqueProperties.resendCooldownSeconds(),
                opaqueProperties.resendWindowSeconds(), opaqueProperties.maxResends())) {
            throw new BusinessException(AuthErrorCode.VERIFICATION_RESEND_LIMITED,
                    "Please wait before requesting another verification code");
        }

        String code = otpCodeService.rotate(request.challengeId(), user.getUserId(), OtpPurpose.FORGOT_PASSWORD);
        challenge.recordResend(now, opaqueProperties.resendWindowSeconds());
        publishOtp(user.getUserId(), user.getEmail(), code);
    }

    private void requirePendingOtp(ForgotPasswordChallenge challenge) {
        if (challenge.getStatus() != ForgotPasswordStatus.PENDING_OTP || challenge.isExpiredAt(Instant.now())) {
            throw new IllegalArgumentException("Password recovery request is no longer active");
        }
    }

    private void requireActive(UserStatus status) {
        if (status != UserStatus.ACTIVE) {
            throw new IllegalArgumentException("Account is not eligible for this operation");
        }
    }

    private void publishOtp(String userId, String email, String code) {
        String eventId = UUID.randomUUID().toString();
        outboxWriter.save(eventId, "AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId, userId, email, code));
    }
}
