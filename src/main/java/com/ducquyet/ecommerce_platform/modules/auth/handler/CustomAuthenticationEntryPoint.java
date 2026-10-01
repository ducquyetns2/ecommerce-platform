package com.ducquyet.ecommerce_platform.modules.auth.handler;

import com.ducquyet.ecommerce_platform.common.error.ProblemDetailWriter;
import com.ducquyet.ecommerce_platform.modules.auth.error.AuthErrorCode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@NullMarked
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private final ProblemDetailWriter problemDetailWriter;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        problemDetailWriter.write(request, response,
                AuthErrorCode.AUTHENTICATION_REQUIRED, "Authentication is required");
    }
}
