package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.modules.auth.entity.UserCredential;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.UserStatus;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.UserNotValidException;
import com.ducquyet.ecommerce_platform.modules.auth.mapper.UserCredentialMapper;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.cache.annotation.Cacheable;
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
    @Cacheable(value = "users", key = "#username")
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var userCredential = userCredentialService.getUserByEmail(username);
        validateUser(userCredential);
        var userPrincipal = userMapper.toUserPrincipal(userCredential);
        Set<String> roles = roleService.getRoleNames(userPrincipal.getUserId());
        userPrincipal.setRoles(roles);
        return userPrincipal;
    }

    private void validateUser(UserCredential user) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UserNotValidException("Account has not been activated");
        }
    }
}
