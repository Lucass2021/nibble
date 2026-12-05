package com.lucasdias.nibble.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.lucasdias.nibble.TestcontainersConfiguration;
import com.lucasdias.nibble.entities.RefreshTokenEntity;
import com.lucasdias.nibble.entities.UserEntity;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

@Import(TestcontainersConfiguration.class)
@DataJpaTest
@Testcontainers
class RefreshTokenRepositoryTest {
    private static final String EMAIL = "lucas@email.com";

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void findAllByUserAndRevokedAtIsNull_ignoresRevokedTokens() {
        UserEntity user = userRepository.save(new UserEntity(EMAIL));

        refreshTokenRepository.save(
                new RefreshTokenEntity(user, "token-hash-1", Instant.now().plus(Duration.ofDays(30))));

        RefreshTokenEntity revokedToken =
                new RefreshTokenEntity(user, "token-hash-2", Instant.now().plus(Duration.ofDays(30)));
        revokedToken.revoke();
        refreshTokenRepository.save(revokedToken);

        List<RefreshTokenEntity> activeTokens = refreshTokenRepository.findAllByUserAndRevokedAtIsNull(user);

        assertEquals(1, activeTokens.size());
        assertEquals("token-hash-1", activeTokens.get(0).getTokenHash());
    }

    @Test
    void deleteByExpiresAtBefore_keepsValidTokens() {
        UserEntity user = userRepository.save(new UserEntity(EMAIL));

        refreshTokenRepository.save(
                new RefreshTokenEntity(user, "token-hash-1", Instant.now().plus(Duration.ofDays(30))));

        refreshTokenRepository.save(
                new RefreshTokenEntity(user, "token-hash-2", Instant.now().minus(Duration.ofDays(1))));

        refreshTokenRepository.deleteByExpiresAtBefore(Instant.now());

        assertEquals(1, refreshTokenRepository.count());
    }
}
