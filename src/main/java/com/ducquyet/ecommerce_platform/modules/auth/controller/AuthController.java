package com.ducquyet.ecommerce_platform.modules.auth.controller;

import com.ducquyet.ecommerce_platform.modules.auth.dto.request.LoginRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.RegisterUserRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.LoginResponse;
import com.ducquyet.ecommerce_platform.modules.auth.model.TokenPair;
import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.AuthService;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.RefreshTokenCookieService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    private final RefreshTokenCookieService refreshTokenCookieService;
    private static final String REFRESH_TOKEN = "refresh_token";

    @PostMapping("/login")
    ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request, HttpServletResponse response) {
        TokenPair tokenPair = authService.login(loginRequest);
        refreshTokenCookieService.addRefreshTokenCookie(tokenPair.refreshToken(), request, response);
        return ResponseEntity.ok(new LoginResponse(tokenPair.accessToken()));
    }

    @PostMapping("/register")
    ResponseEntity<ChallengeCodeResponse> register(@Valid @RequestBody RegisterUserRequest registeredRequest) {
        var challengeCodeResponse=authService.register(registeredRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(challengeCodeResponse);
    }

    @PostMapping("/refresh")
    ResponseEntity<LoginResponse> refresh(
            @CookieValue(name = REFRESH_TOKEN, required = false)
            String refreshToken,
            HttpServletRequest request, HttpServletResponse response
    ) {
        TokenPair tokenPair = authService.refresh(refreshToken);
        refreshTokenCookieService.addRefreshTokenCookie(tokenPair.refreshToken(), request, response);
        return ResponseEntity.ok(new LoginResponse(tokenPair.accessToken()));
    }

    @PostMapping("/logout")
    ResponseEntity<Void> logout(
            @AuthenticationPrincipal UserPrincipal principal,
            @CookieValue(name = REFRESH_TOKEN, required = false) String refreshToken,
            HttpServletRequest request, HttpServletResponse response
    ) {
        String userId = principal != null ? principal.getUserId() : null;
        authService.Logout(userId, refreshToken);
        refreshTokenCookieService.deleteRefreshToken(request, response);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/logout-all")
    ResponseEntity<Void> logoutAll(
            @AuthenticationPrincipal UserPrincipal principal,
            HttpServletRequest request, HttpServletResponse response
    ) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        authService.LogoutAll(principal.getUserId());
        refreshTokenCookieService.deleteRefreshToken(request, response);
        return ResponseEntity.noContent().build();
    }

}
