package com.lucasdias.nibble.services.auth;

import com.lucasdias.nibble.configs.MagicLinkProperties;
import com.lucasdias.nibble.entities.LoginTokenEntity;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.exceptions.InvalidLoginException;
import com.lucasdias.nibble.exceptions.TooManyLoginRequestsException;
import com.lucasdias.nibble.repositories.LoginTokenRepository;
import com.lucasdias.nibble.repositories.UserRepository;
import com.lucasdias.nibble.services.email.EmailService;
import com.lucasdias.nibble.utils.SecureTokenUtils;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MagicLinkService {
    private static final int MAX_ATTEMPTS = 5;
    private static final int MAX_LINK_REQUESTS = 3;

    private final UserRepository userRepository;
    private final LoginTokenRepository loginTokenRepository;
    private final MagicLinkProperties properties;
    private final EmailService emailService;

    public void requestLink(String email) {
        String userEmail = email.toLowerCase();
        UserEntity user = userRepository.findByEmail(userEmail).orElseGet(() -> createUser(userEmail));

        long activeTokenCount = loginTokenRepository.countByUserAndExpiresAtAfter(user, Instant.now());

        if (activeTokenCount >= MAX_LINK_REQUESTS) {
            throw new TooManyLoginRequestsException();
        }

        String token = SecureTokenUtils.generate();

        String code = SecureTokenUtils.generateCode();
        Instant expiresAt = Instant.now().plus(properties.expiration());

        LoginTokenEntity loginToken =
                new LoginTokenEntity(user, SecureTokenUtils.sha256(token), SecureTokenUtils.sha256(code), expiresAt);
        loginTokenRepository.save(loginToken);

        emailService.sendLoginEmail(email, token, code);
    }

    @Transactional(noRollbackFor = InvalidLoginException.class)
    public UserEntity verifyToken(String token) {
        LoginTokenEntity loginToken = loginTokenRepository
                .findByTokenHash(SecureTokenUtils.sha256(token))
                .orElseThrow(() -> new InvalidLoginException());

        return consume(loginToken);
    }

    @Transactional(noRollbackFor = InvalidLoginException.class)
    public UserEntity verifyCode(String email, String code) {
        String userEmail = email.toLowerCase();
        UserEntity user = userRepository.findByEmail(userEmail).orElseThrow(() -> new InvalidLoginException());

        LoginTokenEntity loginToken =
                loginTokenRepository.findFirstByUserOrderByIdDesc(user).orElseThrow(() -> new InvalidLoginException());

        if (loginToken.getAttempts() >= MAX_ATTEMPTS) {
            throw new InvalidLoginException();
        }

        if (!SecureTokenUtils.sha256(code).equals(loginToken.getCodeHash())) {
            loginToken.registerFailedAttempt();
            throw new InvalidLoginException();
        }

        return consume(loginToken);
    }

    private UserEntity consume(LoginTokenEntity loginToken) {
        if (Instant.now().isAfter(loginToken.getExpiresAt())) {
            throw new InvalidLoginException();
        }

        if (loginToken.getUsedAt() != null) {
            throw new InvalidLoginException();
        }

        loginToken.markUsed();

        return loginToken.getUser();
    }

    private UserEntity createUser(String email) {
        try {
            return userRepository.save(new UserEntity(email));
        } catch (DataIntegrityViolationException error) {
            return userRepository.findByEmail(email).orElseThrow(() -> error);
        }
    }
}
