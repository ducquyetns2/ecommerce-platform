package com.ducquyet.ecommerce_platform.event_contract.auth;

public record EmailVerificationRequestedEvent(String userId, String email, String code) {
}
