package com.ducquyet.ecommerce_platform.modules.auth.mapper;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleMapper {
    public Collection<? extends GrantedAuthority> toGrantedAuthorities(Set<String> roles) {
        return roles.stream().map(SimpleGrantedAuthority::new)
                .collect(Collectors.toUnmodifiableSet());
    }

    public Set<String> toStringRoles(Collection<? extends GrantedAuthority> authorities) {
        return authorities.stream()
                .filter(SimpleGrantedAuthority.class::isInstance)
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toUnmodifiableSet());
    }
}
