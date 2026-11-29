package com.lucasdias.nibble.auth.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import com.lucasdias.nibble.auth.domain.InvalidLoginException;
import com.lucasdias.nibble.auth.domain.RefreshToken;
import com.lucasdias.nibble.auth.domain.RefreshTokenRepository;
import com.lucasdias.nibble.user.domain.User;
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

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(EMAIL);
    }

    @Test
    void consumeRefreshToken_revokesAllWhenTokenWasAlreadyRevoked() {
        Instant expiresAt = Instant.now().plus(Duration.ofDays(30));
        RefreshToken stolenToken = new RefreshToken(user, "stolen-hash", expiresAt);
        stolenToken.revoke();
        RefreshToken activeToken = new RefreshToken(user, "active-hash", expiresAt);

        when(refreshTokenRepository.findByTokenHash(SecureTokens.sha256(TOKEN))).thenReturn(Optional.of(stolenToken));
        when(refreshTokenRepository.findAllByUserAndRevokedAtIsNull(user)).thenReturn(List.of(activeToken));

        assertThrows(InvalidLoginException.class, () -> refreshTokenService.consumeRefreshToken(TOKEN));
        assertNotNull(activeToken.getRevokedAt());
    }

    @Test
    void consumeRefreshToken_throwsWhenTokenIsExpired() {
        Instant expiresAt = Instant.now().minus(Duration.ofMinutes(1));
        RefreshToken expiredToken = new RefreshToken(user, "expired-token", expiresAt);

        when(refreshTokenRepository.findByTokenHash(SecureTokens.sha256(TOKEN))).thenReturn(Optional.of(expiredToken));

        assertThrows(InvalidLoginException.class, () -> refreshTokenService.consumeRefreshToken(TOKEN));
    }

    @Test
    void consumeRefreshToken_revokesTokenAndReturnsUser() {
        Instant expiresAt = Instant.now().plus(Duration.ofDays(30));
        RefreshToken validToken = new RefreshToken(user, "valid-token", expiresAt);

        when(refreshTokenRepository.findByTokenHash(SecureTokens.sha256(TOKEN))).thenReturn(Optional.of(validToken));

        User result = refreshTokenService.consumeRefreshToken(TOKEN);
        assertEquals(user, result);
        assertNotNull(validToken.getRevokedAt());
    }
}
