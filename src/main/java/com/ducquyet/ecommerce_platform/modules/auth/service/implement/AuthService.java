package com.ducquyet.ecommerce_platform.modules.auth.service.implement;

import com.ducquyet.ecommerce_platform.event_contract.auth.EmailVerificationRequestedEvent;
import com.ducquyet.ecommerce_platform.infrustructure.outbox.service.OutboxWriter;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.LoginRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.request.RegisterUserRequest;
import com.ducquyet.ecommerce_platform.modules.auth.dto.response.ChallengeCodeResponse;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.OtpPurpose;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import com.ducquyet.ecommerce_platform.modules.auth.error.exceptions.TokenNotValidException;
import com.ducquyet.ecommerce_platform.modules.auth.jwt.JwtService;
import com.ducquyet.ecommerce_platform.modules.auth.model.TokenPair;
import com.ducquyet.ecommerce_platform.modules.auth.model.UserPrincipal;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserService userService;
    private final RoleService roleService;
    private final RefreshTokenService refreshTokenService;
    private final OtpCodeService otpCodeService;
    private final OutboxWriter outboxWriter;

    @Transactional
    public TokenPair login(LoginRequest loginRequest) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email().value(), loginRequest.password())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        var userPrincipal = (UserPrincipal) authentication.getPrincipal();
        assert userPrincipal != null;
        var accessToken = jwtService.generateToken(userPrincipal.getUserId(), userPrincipal.getRoles());
        var refreshToken = refreshTokenService.create(userPrincipal.getUserId());
        return new TokenPair(accessToken, refreshToken);
    }

    @Transactional
    public ChallengeCodeResponse register(RegisterUserRequest registeredRequest) {
        String email = registeredRequest.email().value();
        String userId = userService.create(registeredRequest);
        String challengeId = UUID.randomUUID().toString();
        // assign role
        roleService.assignRole(userId, RoleType.USER);
        String code = otpCodeService.create(challengeId, userId, OtpPurpose.VERIFY_EMAIL);
        // Save outbox event
        String eventId= UUID.randomUUID().toString();
        outboxWriter.save(eventId,"AUTH", userId, "auth.email_verification_requested",
                new EmailVerificationRequestedEvent(eventId,userId, email, code));
        return new ChallengeCodeResponse(challengeId);
    }

    @Transactional
    public TokenPair refresh(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new TokenNotValidException("Refresh token is empty");
        }
        var refreshToken = refreshTokenService.getValidToken(rawToken);
        Set<String> roleNames = roleService.getRoleNames(refreshToken.getUserId());
        var newAccessToken = jwtService.generateToken(refreshToken.getUserId(), roleNames);
        var newRefreshToken = refreshTokenService.rotate(refreshToken);
        return new TokenPair(newAccessToken, newRefreshToken);
    }

    @Transactional
    public void Logout(String userId, String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokenService.revokeToken(refreshToken, userId);
        }
    }

    public void LogoutAll(String userId) {
        refreshTokenService.revokeAllToken(userId);
    }
}
