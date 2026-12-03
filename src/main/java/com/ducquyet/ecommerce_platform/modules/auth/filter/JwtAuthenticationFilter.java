package com.ducquyet.ecommerce_platform.modules.auth.filter;

import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.TokenNotValidException;
import com.ducquyet.ecommerce_platform.modules.auth.jwt.JwtService;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.UserCredentialService;
import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserCredentialService userCredentialService;
    private static final List<String> EXCLUDED_PREFIX = List.of("/public","/auth/login",
            "/auth/register","/auth/refresh","/auth/logout","/auth/forgot-password","auth/verify-email");
    private final AuthenticationEntryPoint authenticationEntryPoint;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,@NonNull HttpServletResponse response,@NonNull FilterChain filterChain) throws ServletException, IOException {
        if (isExcludedPrefix(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        String jwt = extractJwt(request);
        if (jwt != null) {
            try {
                Claims claims = jwtService.extractClaims(jwt);
                String userId = claims.getSubject();

                var authState = userCredentialService.getAuthenticationState(userId).orElse(null);
                Long tokenAuthVersion = claims.get("auth_version", Long.class);
                if (authState == null || !authState.isActive()
                        || tokenAuthVersion == null || tokenAuthVersion != authState.authVersion()) {
                    SecurityContextHolder.clearContext();
                    authenticationEntryPoint.commence(request, response, new BadCredentialsException("Invalid authentication token"));
                    return;
                }
                var userPrincipal = UserPrincipal.builder()
                        .userId(userId)
                        .roles(jwtService.extractRoles(claims))
                        .authVersion(authState.authVersion())
                        .build();
                var authentication = new UsernamePasswordAuthenticationToken(
                        userPrincipal, null, userPrincipal.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (TokenNotValidException | JwtException | IllegalArgumentException e) {
                SecurityContextHolder.clearContext();
                authenticationEntryPoint.commence(request, response, new BadCredentialsException("Invalid authentication token"));
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private boolean isExcludedPrefix(HttpServletRequest request) {
        return EXCLUDED_PREFIX.stream().anyMatch(request.getServletPath()::startsWith);
    }

    private String extractJwt(HttpServletRequest request) {
        String token = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (token == null || !token.startsWith("Bearer ")) {
            return null;
        }
        return token.substring(7);
    }
}
