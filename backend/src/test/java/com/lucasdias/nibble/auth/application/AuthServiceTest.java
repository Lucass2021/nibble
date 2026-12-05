package com.lucasdias.nibble.auth.application;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.lucasdias.nibble.TestcontainersConfiguration;
import com.lucasdias.nibble.auth.domain.InvalidLoginException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "jwt.secret=dGVzdC1vbmx5LWp3dC1zZWNyZXQtbm90LWZvci1wcm9kdWN0aW9u")
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Test
    void verifyToken_invalidToken_throwsInvalidLogin() {
        assertThrows(InvalidLoginException.class, () -> authService.verifyToken("invalid-token"));
    }
}
