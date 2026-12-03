package com.lucasdias.nibble.auth.application;

import com.lucasdias.nibble.auth.domain.InvalidLoginException;
import com.lucasdias.nibble.auth.infrastructure.security.JwtService;
import com.lucasdias.nibble.auth.infrastructure.web.dto.AuthResponse;
import com.lucasdias.nibble.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final MagicLinkService magicLinkService;
    private final RefreshTokenService refreshTokenService;
    private final JwtService jwtService;

    @Transactional(noRollbackFor = InvalidLoginException.class)
    public AuthResponse refresh(String refreshToken) {
        User user = refreshTokenService.consumeRefreshToken(refreshToken);
        return createTokens(user);
    }

    @Transactional(noRollbackFor = InvalidLoginException.class)
    public AuthResponse verifyToken(String token) {
        User user = magicLinkService.verifyToken(token);
        return createTokens(user);
    }

    @Transactional(noRollbackFor = InvalidLoginException.class)
    public AuthResponse verifyCode(String email, String code) {
        User user = magicLinkService.verifyCode(email, code);
        return createTokens(user);
    }

    private AuthResponse createTokens(User user) {
        String jwt = jwtService.generate(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthResponse(jwt, refreshToken);
    }
}
