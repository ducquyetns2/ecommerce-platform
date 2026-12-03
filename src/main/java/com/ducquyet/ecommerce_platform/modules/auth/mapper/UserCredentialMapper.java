package com.ducquyet.ecommerce_platform.modules.auth.mapper;

import com.ducquyet.ecommerce_platform.modules.auth.entity.UserCredential;
import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import org.springframework.stereotype.Component;

@Component
public class UserCredentialMapper {
    public UserPrincipal toUserPrincipal(UserCredential userCredential) {
        return UserPrincipal.builder()
                .userId(userCredential.getUserId())
                .email(userCredential.getEmail())
                .password(userCredential.getPassword())
                .status(userCredential.getStatus())
                .authVersion(userCredential.getAuthVersion())
                .build();
    }
}
