package com.ducquyet.ecommerce_platform.modules.auth.jwt.implement;

import com.ducquyet.ecommerce_platform.modules.auth.config.TokenProperties;
import com.ducquyet.ecommerce_platform.modules.auth.jwt.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.sql.Date;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {
    private final TokenProperties tokenProperties;
    private final SecretKey secretKey;
    private final static String AUTHORITIES = "authorities";
    private final static String AUTH_VERSION = "auth_version";

    @Override
    public String generateToken(String subject, Set<String> roles, long authVersion) {
        var expiration = Date.from(
                Instant.now().plus(tokenProperties.accessTokenExpiration(), ChronoUnit.MINUTES)
        );
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(subject)
                .issuer(tokenProperties.issuer())
                .issuedAt(Date.from(Instant.now()))
                .expiration(expiration)
                .claim(AUTHORITIES, roles)
                .claim(AUTH_VERSION, authVersion)
                .signWith(secretKey)
                .compact();
    }

    @Override
    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .requireIssuer(tokenProperties.issuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @Override
    public Set<String> extractAuthorities(Claims claims) {
        Object roles = claims.get(AUTHORITIES);
        if (!(roles instanceof Collection<?> collection)) {
            return Set.of();
        }
        return collection.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .collect(Collectors.toUnmodifiableSet());
    }
}

