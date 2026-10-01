package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.config.OpaqueProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RefreshTokenCookieService {
    private final OpaqueProperties opaqueProperties;
    private static final String REFRESH_TOKEN = "refresh_token";

    public void addRefreshTokenCookie(String refreshToken, HttpServletRequest request, HttpServletResponse response) {
        var expiration = Duration.ofDays(opaqueProperties.getRefreshTokenExpiration());
        var refreshCookie = ResponseCookie.from(REFRESH_TOKEN, refreshToken)
                .httpOnly(true)
                .sameSite("Lax")
                .path(request.getContextPath() + "/auth")
                .maxAge(expiration)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }

    public void deleteRefreshToken(HttpServletRequest request, HttpServletResponse response) {
        var refreshCookie = ResponseCookie.from(REFRESH_TOKEN, "")
                .httpOnly(true)
                .sameSite("Lax")
                .path(request.getContextPath() + "/auth")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
    }
}
