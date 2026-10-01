package com.ducquyet.ecommerce_platform.modules.auth.controller;

import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.VerificationEmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "auth/verification/email")
@RequiredArgsConstructor
public class VerificationEmailController {
    private final VerificationEmailService verificationService;

    @PostMapping
    public ResponseEntity<Void> verifyEmail(@Valid @RequestBody VerifyCodeRequest request) {
        verificationService.verifyEmail(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("resend-otp")
    public ResponseEntity<Void> resendOtp(@Valid @RequestBody ResendCodeRequest request) {
        verificationService.resendOtp(request);
        return ResponseEntity.accepted().build();
    }
}
