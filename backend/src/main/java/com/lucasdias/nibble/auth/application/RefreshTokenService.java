package com.lucasdias.nibble.auth.application;

import com.lucasdias.nibble.auth.domain.InvalidLoginException;
import com.lucasdias.nibble.auth.domain.RefreshToken;
import com.lucasdias.nibble.auth.domain.RefreshTokenRepository;
import com.lucasdias.nibble.user.domain.User;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenProperties refreshTokenProperties;

    public String createRefreshToken(User user) {
        String token = SecureTokens.generate();

        Instant expiresAt = Instant.now().plus(refreshTokenProperties.expiration());

        RefreshToken refreshToken = new RefreshToken(user, SecureTokens.sha256(token), expiresAt);
        refreshTokenRepository.save(refreshToken);

        return token;
    }

    @Transactional(noRollbackFor = InvalidLoginException.class)
    public User consumeRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(SecureTokens.sha256(token))
                .orElseThrow(() -> new InvalidLoginException());

        if (refreshToken.getRevokedAt() != null) {
            refreshTokenRepository
                    .findAllByUserAndRevokedAtIsNull(refreshToken.getUser())
                    .forEach(RefreshToken::revoke);

            throw new InvalidLoginException();
        }

        if (Instant.now().isAfter(refreshToken.getExpiresAt())) {
            throw new InvalidLoginException();
        }

        refreshToken.revoke();

        return refreshToken.getUser();
    }

    @Transactional
    public void revokeRefreshToken(String token) {
        refreshTokenRepository.findByTokenHash(SecureTokens.sha256(token)).ifPresent(RefreshToken::revoke);
    }
}
