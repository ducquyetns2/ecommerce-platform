package com.ducquyet.ecommerce_platform.common.security;

import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityAuditorAware implements AuditorAware<String> {

    @Override
    public @NullMarked Optional<String> getCurrentAuditor() {
        var authentication= SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken || authentication.getPrincipal() == null) {
            return Optional.empty();
        }
        UserPrincipal userPrincipal=(UserPrincipal) authentication.getPrincipal();
        return Optional.of(userPrincipal.getUserId());
    }
}
