package com.ducquyet.ecommerce_platform.modules.auth.jwt.config;

import com.ducquyet.ecommerce_platform.modules.auth.config.TokenProperties;
import io.jsonwebtoken.security.Keys;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtKeyConfig {
    @Bean
    public SecretKey secretKey(TokenProperties jwtProperties) {
        return Keys.hmacShaKeyFor(jwtProperties.secretKey().getBytes(StandardCharsets.UTF_8));
    }
}
