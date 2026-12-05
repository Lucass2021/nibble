package com.lucasdias.nibble.services.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import com.lucasdias.nibble.TestcontainersConfiguration;
import com.lucasdias.nibble.entities.LoginTokenEntity;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.exceptions.InvalidLoginException;
import com.lucasdias.nibble.repositories.LoginTokenRepository;
import com.lucasdias.nibble.repositories.UserRepository;
import com.lucasdias.nibble.utils.SecureTokenUtils;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "jwt.secret=dGVzdC1vbmx5LWp3dC1zZWNyZXQtbm90LWZvci1wcm9kdWN0aW9u")
class MagicLinkServiceConcurrencyTest {
    private static final String EMAIL = "concurrent-login@email.com";
    private static final String CODE = "123456";
    private static final int REQUESTS = 5;

    @Autowired
    private MagicLinkService magicLinkService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoginTokenRepository loginTokenRepository;

    @Test
    void verifyCode_sameCodeManyTimesAtOnce_logsInOnlyOnce() throws Exception {
        UserEntity user = userRepository.save(new UserEntity(EMAIL));

        loginTokenRepository.save(new LoginTokenEntity(
                user, "token-hash", SecureTokenUtils.sha256(CODE), Instant.now().plus(Duration.ofMinutes(15))));

        CountDownLatch start = new CountDownLatch(1);
        List<Future<UserEntity>> results = new ArrayList<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(REQUESTS)) {
            for (int i = 0; i < REQUESTS; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    return magicLinkService.verifyCode(EMAIL, CODE);
                }));
            }

            start.countDown();

            int logins = 0;

            for (Future<UserEntity> result : results) {
                try {
                    result.get();
                    logins++;
                } catch (ExecutionException error) {
                    assertInstanceOf(InvalidLoginException.class, error.getCause());
                }
            }

            assertEquals(1, logins);
        }
    }
}
