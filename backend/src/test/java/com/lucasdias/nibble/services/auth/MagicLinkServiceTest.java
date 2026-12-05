package com.lucasdias.nibble.services.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.lucasdias.nibble.configs.MagicLinkProperties;
import com.lucasdias.nibble.entities.LoginTokenEntity;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.exceptions.InvalidLoginException;
import com.lucasdias.nibble.exceptions.TooManyLoginRequestsException;
import com.lucasdias.nibble.repositories.LoginTokenRepository;
import com.lucasdias.nibble.repositories.UserRepository;
import com.lucasdias.nibble.services.email.EmailService;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MagicLinkServiceTest {
    private static final String EMAIL = "lucas@email.com";
    private static final String CODE = "123456";
    private static final String CODE_HASH = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";

    @Mock
    private UserRepository userRepository;

    @Mock
    private LoginTokenRepository loginTokenRepository;

    @Mock
    private EmailService emailService;

    @Mock
    private MagicLinkProperties properties;

    @InjectMocks
    private MagicLinkService magicLinkService;

    private UserEntity user;

    @BeforeEach
    void setUp() {
        user = new UserEntity(EMAIL);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
    }

    @Test
    void requestLink_throwsWhenThreeLinksAreActive() {
        when(loginTokenRepository.countByUserAndExpiresAtAfter(eq(user), any(Instant.class)))
                .thenReturn(3L);

        assertThrows(TooManyLoginRequestsException.class, () -> magicLinkService.requestLink(EMAIL));

        verify(emailService, never()).sendLoginEmail(anyString(), anyString(), anyString());
    }

    @Test
    void verifyCode_throwsWhenTokenHasFiveFailedAttempts() {
        LoginTokenEntity loginToken = new LoginTokenEntity(
                user, "token-hash", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15)));

        for (int i = 0; i < 5; i++) {
            loginToken.registerFailedAttempt();
        }

        when(loginTokenRepository.findFirstByUserOrderByIdDesc(user)).thenReturn(Optional.of(loginToken));

        assertThrows(InvalidLoginException.class, () -> magicLinkService.verifyCode(EMAIL, CODE));
    }

    @Test
    void verifyCode_registersAttemptWhenCodeIsWrong() {
        LoginTokenEntity loginToken = new LoginTokenEntity(
                user, "token-hash", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15)));
        int expectedAttempts = 1;

        when(loginTokenRepository.findFirstByUserOrderByIdDesc(user)).thenReturn(Optional.of(loginToken));

        assertThrows(InvalidLoginException.class, () -> magicLinkService.verifyCode(EMAIL, "123123"));
        assertEquals(expectedAttempts, loginToken.getAttempts());
    }

    @Test
    void verifyCode_returnsUserWhenCodeIsRight() {
        LoginTokenEntity loginToken = new LoginTokenEntity(
                user, "token-hash", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15)));

        when(loginTokenRepository.findFirstByUserOrderByIdDesc(user)).thenReturn(Optional.of(loginToken));

        UserEntity result = magicLinkService.verifyCode(EMAIL, CODE);

        assertEquals(user, result);
        assertNotNull(loginToken.getUsedAt());
    }

    @Test
    void verifyCode_findsUserWhenEmailIsUppercase() {
        LoginTokenEntity loginToken = new LoginTokenEntity(
                user, "token-hash", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15)));

        when(loginTokenRepository.findFirstByUserOrderByIdDesc(user)).thenReturn(Optional.of(loginToken));

        UserEntity result = magicLinkService.verifyCode(EMAIL.toUpperCase(), CODE);

        assertEquals(user, result);
    }

    @Test
    void verifyCode_throwsWhenTokenIsExpired() {
        LoginTokenEntity loginToken = new LoginTokenEntity(
                user, "token-hash", CODE_HASH, Instant.now().minus(Duration.ofMinutes(15)));

        when(loginTokenRepository.findFirstByUserOrderByIdDesc(user)).thenReturn(Optional.of(loginToken));

        assertThrows(InvalidLoginException.class, () -> magicLinkService.verifyCode(EMAIL, CODE));
        assertNull(loginToken.getUsedAt());
    }

    @Test
    void verifyCode_throwsWhenTokenWasAlreadyUsed() {
        LoginTokenEntity loginToken = new LoginTokenEntity(
                user, "token-hash", CODE_HASH, Instant.now().plus(Duration.ofMinutes(15)));
        loginToken.markUsed();

        when(loginTokenRepository.findFirstByUserOrderByIdDesc(user)).thenReturn(Optional.of(loginToken));

        assertThrows(InvalidLoginException.class, () -> magicLinkService.verifyCode(EMAIL, CODE));
    }
}
