package com.lucasdias.nibble.services.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.lucasdias.nibble.configs.JwtProperties;
import com.lucasdias.nibble.entities.UserEntity;
import io.jsonwebtoken.JwtException;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class JwtServiceTest {
    private static final String SECRET = "dGVzdC1vbmx5LWp3dC1zZWNyZXQtbm90LWZvci1wcm9kdWN0aW9u";
    private static final String OTHER_SECRET = "YW5vdGhlci1zZWNyZXQtb25seS1mb3Itand0LXRlc3RzLTEyMzQ1Ng==";
    private static final String EMAIL = "lucas@email.com";

    private JwtService jwtService;
    private UserEntity user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(new JwtProperties(SECRET, Duration.ofMinutes(15)));
        user = new UserEntity(EMAIL);
        ReflectionTestUtils.setField(user, "id", 7L);
    }

    @Test
    void parseUserId_returnsIdFromGeneratedToken() {
        String jwt = jwtService.generate(user);

        assertEquals(7L, jwtService.parseUserId(jwt));
    }

    @Test
    void parseUserId_throwsWhenTokenWasSignedWithAnotherSecret() {
        JwtService attackerJwtService = new JwtService(new JwtProperties(OTHER_SECRET, Duration.ofMinutes(15)));
        String fakeJwt = attackerJwtService.generate(user);

        assertThrows(JwtException.class, () -> jwtService.parseUserId(fakeJwt));
    }

    @Test
    void parseUserId_throwsWhenTokenIsExpired() {
        JwtService expiredJwtService = new JwtService(new JwtProperties(SECRET, Duration.ofMinutes(-1)));
        String expiredJwt = expiredJwtService.generate(user);

        assertThrows(JwtException.class, () -> jwtService.parseUserId(expiredJwt));
    }
}
