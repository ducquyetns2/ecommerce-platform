package com.ducquyet.ecommerce_platform.auth.service;

import com.ducquyet.ecommerce_platform.modules.auth.dto.request.LoginRequest;
import com.ducquyet.ecommerce_platform.modules.auth.jwt.JwtService;
import com.ducquyet.ecommerce_platform.common.model.Email;
import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @InjectMocks
    AuthService authService;
    @Mock
    AuthenticationManager authenticationManager;
    @Mock
    JwtService jwtService;
    @Mock
    UserService userService;
    @Mock
    RoleService roleService;
    @Mock
    RefreshTokenService refreshTokenService;
    @Mock
    OtpCodeService otpCodeService;
    @Mock
    ApplicationEventPublisher publisher;
    LoginRequest loginRequest;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(null);
        loginRequest = new LoginRequest(new Email("ducquyet123@gmail.com"), "ducquyet");
    }

    @AfterEach
    void clearUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void login_wrongCredential_throwException() {
        Mockito.when(authenticationManager.authenticate(Mockito.any()))
                .thenThrow(BadCredentialsException.class);
        var exception= Assertions.assertThrows(BadCredentialsException.class, () -> {
            authService.login(loginRequest);
        });
        Mockito.verify(jwtService,Mockito.never())
                .generateToken(Mockito.any(),Mockito.any());
    }
    @Test
    void login_success_returnTokenPair() {
        var user= UserPrincipal.builder()
                .userId("ducquyet123")
                .roles(Set.of("ROLE_USER"))
                .build();
        var authentication=new UsernamePasswordAuthenticationToken(user,null, Set.of());
        Mockito.when(authenticationManager.authenticate(Mockito.any()))
                .thenReturn(authentication);
        Mockito.when(jwtService.generateToken(Mockito.any(),Mockito.any()))
                .thenReturn("access token");
        Mockito.when(refreshTokenService.create(Mockito.any()))
                .thenReturn("refresh token");
        var tokenPair=authService.login(loginRequest);
        Assertions.assertNotNull(tokenPair);
        Assertions.assertEquals("access token",tokenPair.accessToken());
        Assertions.assertEquals("refresh token",tokenPair.refreshToken());
    }
}
