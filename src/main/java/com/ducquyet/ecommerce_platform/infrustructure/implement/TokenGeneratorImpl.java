package com.ducquyet.ecommerce_platform.infrustructure.implement;

import com.ducquyet.ecommerce_platform.infrustructure.TokenGenerator;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
public class TokenGeneratorImpl implements TokenGenerator{
    private final static int TOKEN_BYTES=32;
    private final SecureRandom secureRandom=new SecureRandom();

    @Override
    public String generateSecureToken() {
        byte[] bytes=new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getEncoder().withoutPadding().encodeToString(bytes);
    }
    @Override
    public String generateOtp() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }
}
