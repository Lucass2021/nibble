package com.lucasdias.nibble.services.auth;

import com.lucasdias.nibble.configs.RefreshTokenProperties;
import com.lucasdias.nibble.entities.RefreshTokenEntity;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.exceptions.InvalidLoginException;
import com.lucasdias.nibble.repositories.RefreshTokenRepository;
import com.lucasdias.nibble.utils.SecureTokenUtils;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenProperties refreshTokenProperties;

    public String createRefreshToken(UserEntity user) {
        String token = SecureTokenUtils.generate();

        Instant expiresAt = Instant.now().plus(refreshTokenProperties.expiration());

        RefreshTokenEntity refreshToken = new RefreshTokenEntity(user, SecureTokenUtils.sha256(token), expiresAt);
        refreshTokenRepository.save(refreshToken);

        return token;
    }

    @Transactional(noRollbackFor = InvalidLoginException.class)
    public UserEntity consumeRefreshToken(String token) {
        RefreshTokenEntity refreshToken = refreshTokenRepository
                .findByTokenHash(SecureTokenUtils.sha256(token))
                .orElseThrow(() -> new InvalidLoginException());

        if (refreshToken.getRevokedAt() != null) {
            refreshTokenRepository
                    .findAllByUserAndRevokedAtIsNull(refreshToken.getUser())
                    .forEach(RefreshTokenEntity::revoke);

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
        refreshTokenRepository.findByTokenHash(SecureTokenUtils.sha256(token)).ifPresent(RefreshTokenEntity::revoke);
    }
}
