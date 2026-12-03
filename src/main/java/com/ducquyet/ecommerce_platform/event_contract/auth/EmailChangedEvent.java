package com.ducquyet.ecommerce_platform.event_contract.auth;

public record EmailChangedEvent(String eventId, String email, String previousEmail) {
}
