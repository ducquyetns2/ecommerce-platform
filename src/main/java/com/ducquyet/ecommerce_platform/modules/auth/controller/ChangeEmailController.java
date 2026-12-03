package com.ducquyet.ecommerce_platform.modules.auth.controller;

import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.ChangeEmailService;
import com.ducquyet.ecommerce_platform.modules.user.dto.request.ChangeEmailRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/auth/me/email")
@RequiredArgsConstructor
public class ChangeEmailController {
    private final ChangeEmailService changeEmailService;

    @PostMapping("/change")
    ResponseEntity<ChallengeCodeResponse> change(@Valid @RequestBody ChangeEmailRequest request,
                                                 @AuthenticationPrincipal UserPrincipal userPrincipal) {
        var response = changeEmailService.change(request, userPrincipal.getUserId());
        return ResponseEntity.accepted().body(response);
    }

    @PostMapping("/confirm/current-email")
    ResponseEntity<ChallengeCodeResponse> confirmCurrentEmail(@Valid @RequestBody VerifyCodeRequest request,
                                                               @AuthenticationPrincipal UserPrincipal userPrincipal) {
        changeEmailService.confirmCurrentEmail(request, userPrincipal.getUserId());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/confirm/current-email/resend-otp")
    ResponseEntity<Void> resendOtpWithCurrentEmail(@Valid @RequestBody ResendCodeRequest request,
                                                   @AuthenticationPrincipal UserPrincipal userPrincipal) {
        changeEmailService.resendOtpWithCurrentEmail(request, userPrincipal.getUserId());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/confirm/new-email")
    ResponseEntity<ChallengeCodeResponse> confirmNewEmail(@Valid @RequestBody VerifyCodeRequest request,
                                                          @AuthenticationPrincipal UserPrincipal userPrincipal) {
        changeEmailService.confirmNewEmail(request, userPrincipal.getUserId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/confirm/new-email/resend-otp")
    ResponseEntity<ChallengeCodeResponse> resendOtpWithNewEmail(@Valid @RequestBody ResendCodeRequest request,
                                                                @AuthenticationPrincipal UserPrincipal userPrincipal) {
        changeEmailService.resendOtpWithNewEmail(request, userPrincipal.getUserId());
        return ResponseEntity.accepted().build();
    }
}

