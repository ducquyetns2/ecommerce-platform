package com.ducquyet.ecommerce_platform.modules.auth.dto.response;

import java.util.Set;

public record UserCredentialDto(Long id, String email, Set<String> roles) {}
