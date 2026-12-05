package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.mapper.UserCredentialMapper;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class UserDetailServiceImpl implements UserDetailsService {
    private final UserCredentialService userCredentialService;
    private final RoleService roleService;
    private final UserCredentialMapper userMapper;

    @Override
    @NullMarked
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var userCredential = userCredentialService.getUserByEmail(username);
        var userPrincipal = userMapper.toUserPrincipal(userCredential);
        Set<String> authorities = roleService.getAuthorities(userPrincipal.getUserId());
        userPrincipal.setRoles(authorities);
        return userPrincipal;
    }
}
