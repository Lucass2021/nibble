package com.lucasdias.nibble.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.lucasdias.nibble.TestcontainersConfiguration;
import com.lucasdias.nibble.entities.LoginTokenEntity;
import com.lucasdias.nibble.entities.UserEntity;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Testcontainers;

@Import(TestcontainersConfiguration.class)
@DataJpaTest
@Testcontainers
class LoginTokenRepositoryTest {
    private static final String EMAIL = "lucas@email.com";
    private static final String CODE_HASH = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";

    @Autowired
    private LoginTokenRepository loginTokenRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void countByUserAndExpiresAtAfter_ignoresExpiredTokens() {
        UserEntity user = userRepository.save(new UserEntity(EMAIL));

        loginTokenRepository.save(new LoginTokenEntity(
                user, "token-hash-1", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15))));

        loginTokenRepository.save(new LoginTokenEntity(
                user, "token-hash-2", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15))));

        loginTokenRepository.save(new LoginTokenEntity(
                user, "token-hash-3", CODE_HASH, Instant.now().minus(Duration.ofMinutes(15))));

        assertEquals(2, loginTokenRepository.countByUserAndExpiresAtAfter(user, Instant.now()));
    }

    @Test
    void deleteByExpiresAtBefore_keepsValidTokens() {
        UserEntity user = userRepository.save(new UserEntity(EMAIL));

        loginTokenRepository.save(new LoginTokenEntity(
                user, "token-hash-1", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15))));

        loginTokenRepository.save(new LoginTokenEntity(
                user, "token-hash-2", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15))));

        loginTokenRepository.save(new LoginTokenEntity(
                user, "token-hash-3", CODE_HASH, Instant.now().minus(Duration.ofMinutes(15))));

        loginTokenRepository.deleteByExpiresAtBefore(Instant.now());

        assertEquals(2, loginTokenRepository.count());
    }

    @Test
    void findFirstByUserOrderByIdDesc_returnsNewestToken() {
        UserEntity user = userRepository.save(new UserEntity(EMAIL));

        loginTokenRepository.save(new LoginTokenEntity(
                user, "token-hash-1", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15))));

        loginTokenRepository.save(new LoginTokenEntity(
                user, "token-hash-2", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15))));

        LoginTokenEntity newest =
                loginTokenRepository.findFirstByUserOrderByIdDesc(user).orElseThrow();

        assertEquals("token-hash-2", newest.getTokenHash());
    }
}
