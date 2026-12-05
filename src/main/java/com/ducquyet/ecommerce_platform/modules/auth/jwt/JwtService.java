package com.ducquyet.ecommerce_platform.modules.auth.jwt;

import io.jsonwebtoken.Claims;

import java.util.Set;

public interface JwtService {
    String generateToken(String subject, Set<String> roles, long authVersion);

    Claims extractClaims(String token);

    Set<String> extractAuthorities(Claims claims);
}
