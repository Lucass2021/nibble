package com.lucasdias.nibble.services.auth;

import com.lucasdias.nibble.dtos.response.AuthResponseDTO;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.exceptions.InvalidLoginException;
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
    public AuthResponseDTO refresh(String refreshToken) {
        UserEntity user = refreshTokenService.consumeRefreshToken(refreshToken);
        return createTokens(user);
    }

    @Transactional(noRollbackFor = InvalidLoginException.class)
    public AuthResponseDTO verifyToken(String token) {
        UserEntity user = magicLinkService.verifyToken(token);
        return createTokens(user);
    }

    @Transactional(noRollbackFor = InvalidLoginException.class)
    public AuthResponseDTO verifyCode(String email, String code) {
        UserEntity user = magicLinkService.verifyCode(email, code);
        return createTokens(user);
    }

    private AuthResponseDTO createTokens(UserEntity user) {
        String jwt = jwtService.generate(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthResponseDTO(jwt, refreshToken);
    }
}
