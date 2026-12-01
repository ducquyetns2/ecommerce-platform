package com.ducquyet.ecommerce_platform.modules.auth.controller;

import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ForgotPasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResetPasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ResetPasswordToken;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.ForgotPasswordService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth/forgot-password")
@RequiredArgsConstructor
public class ForgotPasswordController {
    private final ForgotPasswordService forgotPasswordService;

    @PostMapping("/request")
    public ResponseEntity<ChallengeCodeResponse> request(@Valid @RequestBody ForgotPasswordRequest request) {
        var challengeCodeResponse = forgotPasswordService.request(request);
        return ResponseEntity.accepted().body(challengeCodeResponse);
    }

    @PostMapping("/confirm")
    public ResponseEntity<ResetPasswordToken> confirm(@Valid @RequestBody VerifyCodeRequest request) {
        var resetPasswordToken = forgotPasswordService.confirm(request);
        return ResponseEntity.accepted().body(resetPasswordToken);
    }

    @PostMapping("/reset")
    public ResponseEntity<Void> reset(@Valid @RequestBody ResetPasswordRequest request) {
        forgotPasswordService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/request/resend-otp")
    public ResponseEntity<Void> resendOtp(@Valid @RequestBody ResendCodeRequest request) {
        forgotPasswordService.resendOtp(request);
        return ResponseEntity.accepted().build();
    }
}
