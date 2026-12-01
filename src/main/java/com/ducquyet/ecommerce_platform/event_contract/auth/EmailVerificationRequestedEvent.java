package com.ducquyet.ecommerce_platform.event_contract.auth;

/** Contains only the information needed to deliver an email verification message. */
public record EmailVerificationRequestedEvent(String eventId,String userId, String email, String code) {
}
