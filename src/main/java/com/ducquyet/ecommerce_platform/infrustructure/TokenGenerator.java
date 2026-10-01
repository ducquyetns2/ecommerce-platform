package com.ducquyet.ecommerce_platform.infrustructure;

public interface TokenGenerator {
    String generateSecureToken();
    String generateOtp();
}
