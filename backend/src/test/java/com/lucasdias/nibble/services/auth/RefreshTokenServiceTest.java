package com.lucasdias.nibble.services.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import com.lucasdias.nibble.configs.RefreshTokenProperties;
import com.lucasdias.nibble.entities.RefreshTokenEntity;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.exceptions.InvalidLoginException;
import com.lucasdias.nibble.repositories.RefreshTokenRepository;
import com.lucasdias.nibble.utils.SecureTokenUtils;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {
    private static final String EMAIL = "lucas@email.com";
    private static final String TOKEN = "refresh-token";

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private RefreshTokenProperties refreshTokenProperties;

    @InjectMocks
    private RefreshTokenService refreshTokenService;

    private UserEntity user;

    @BeforeEach
    void setUp() {
        user = new UserEntity(EMAIL);
    }

    @Test
    void consumeRefreshToken_revokesAllWhenTokenWasAlreadyRevoked() {
        Instant expiresAt = Instant.now().plus(Duration.ofDays(30));
        RefreshTokenEntity stolenToken = new RefreshTokenEntity(user, "stolen-hash", expiresAt);
        stolenToken.revoke();
        RefreshTokenEntity activeToken = new RefreshTokenEntity(user, "active-hash", expiresAt);

        when(refreshTokenRepository.findByTokenHash(SecureTokenUtils.sha256(TOKEN)))
                .thenReturn(Optional.of(stolenToken));
        when(refreshTokenRepository.findAllByUserAndRevokedAtIsNull(user)).thenReturn(List.of(activeToken));

        assertThrows(InvalidLoginException.class, () -> refreshTokenService.consumeRefreshToken(TOKEN));
        assertNotNull(activeToken.getRevokedAt());
    }

    @Test
    void consumeRefreshToken_throwsWhenTokenIsExpired() {
        Instant expiresAt = Instant.now().minus(Duration.ofMinutes(1));
        RefreshTokenEntity expiredToken = new RefreshTokenEntity(user, "expired-token", expiresAt);

        when(refreshTokenRepository.findByTokenHash(SecureTokenUtils.sha256(TOKEN)))
                .thenReturn(Optional.of(expiredToken));

        assertThrows(InvalidLoginException.class, () -> refreshTokenService.consumeRefreshToken(TOKEN));
    }

    @Test
    void consumeRefreshToken_revokesTokenAndReturnsUser() {
        Instant expiresAt = Instant.now().plus(Duration.ofDays(30));
        RefreshTokenEntity validToken = new RefreshTokenEntity(user, "valid-token", expiresAt);

        when(refreshTokenRepository.findByTokenHash(SecureTokenUtils.sha256(TOKEN)))
                .thenReturn(Optional.of(validToken));

        UserEntity result = refreshTokenService.consumeRefreshToken(TOKEN);
        assertEquals(user, result);
        assertNotNull(validToken.getRevokedAt());
    }
}
