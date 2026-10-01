package com.ducquyet.ecommerce_platform.modules.auth.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
@Builder
public class UserPrincipal implements UserDetails {
    private String userId;
    private String email;
    private String password;
    @Setter
    private Set<String> roles;

    @Override
    public @NullMarked Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream().map(SimpleGrantedAuthority::new)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public @NullMarked String getUsername() {
        return this.email;
    }
}
