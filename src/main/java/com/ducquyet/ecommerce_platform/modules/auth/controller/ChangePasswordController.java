package com.ducquyet.ecommerce_platform.modules.auth.controller;

import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ChangePasswordRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.ResendCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.VerifyCodeRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.ChangePasswordService;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.RefreshTokenCookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/auth/me/password")
@RequiredArgsConstructor
public class ChangePasswordController {
    private final ChangePasswordService changePasswordService;
    private final RefreshTokenCookieService refreshTokenCookieService;

    @PostMapping("/change")
    ResponseEntity<ChallengeCodeResponse> change(@Valid @RequestBody ChangePasswordRequest request,
                                                 @AuthenticationPrincipal UserPrincipal userPrincipal) {
        var challengeCodeResponse = changePasswordService.change(request, userPrincipal.getUserId());
        return ResponseEntity.accepted().body(challengeCodeResponse);
    }

    @PostMapping("/confirm")
    ResponseEntity<ChallengeCodeResponse> confirm(@Valid @RequestBody VerifyCodeRequest verifyRequest,
                                                   @AuthenticationPrincipal UserPrincipal userPrincipal,
                                                   HttpServletRequest request,
                                                   HttpServletResponse response) {
        changePasswordService.confirm(verifyRequest, userPrincipal.getUserId());
        refreshTokenCookieService.deleteRefreshToken(request, response);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/change/resend-otp")
    ResponseEntity<ChallengeCodeResponse> resendOtp(@Valid @RequestBody ResendCodeRequest resendCodeRequest,
                                                    @AuthenticationPrincipal UserPrincipal userPrincipal) {
        changePasswordService.resendOtp(resendCodeRequest, userPrincipal.getUserId());
        return ResponseEntity.accepted().build();
    }
}
