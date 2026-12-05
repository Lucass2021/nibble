package com.lucasdias.nibble.services.auth;

import static org.junit.jupiter.api.Assertions.*;

import com.lucasdias.nibble.TestcontainersConfiguration;
import com.lucasdias.nibble.entities.LoginTokenEntity;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.exceptions.InvalidLoginException;
import com.lucasdias.nibble.repositories.LoginTokenRepository;
import com.lucasdias.nibble.repositories.UserRepository;
import com.lucasdias.nibble.services.email.EmailService;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "jwt.secret=dGVzdC1vbmx5LWp3dC1zZWNyZXQtbm90LWZvci1wcm9kdWN0aW9u")
class MagicLinkServiceConcurrencyTest {
    private static final String EMAIL = "concurrent-login@email.com";
    private static final String CODE = "123456";
    private static final int REQUESTS = 5;
    private static final String NEW_EMAIL = "first-login@email.com";
    private static final int LINK_REQUESTS = 3;

    @Autowired
    private MagicLinkService magicLinkService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoginTokenRepository loginTokenRepository;

    @MockitoBean
    private EmailService emailService;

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

    @Test
    void requestLink_newEmailManyTimesAtOnce_createsOneUser() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Void>> results = new ArrayList<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(LINK_REQUESTS)) {
            for (int i = 0; i < LINK_REQUESTS; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    magicLinkService.requestLink(NEW_EMAIL);
                    return null;
                }));
            }

            start.countDown();

            for (Future<Void> result : results) {
                result.get();
            }
        }

        assertTrue(userRepository.findByEmail(NEW_EMAIL).isPresent());
    }
}
