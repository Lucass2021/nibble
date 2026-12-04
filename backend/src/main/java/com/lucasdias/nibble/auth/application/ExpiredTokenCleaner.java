package com.lucasdias.nibble.auth.application;

import com.lucasdias.nibble.auth.domain.LoginTokenRepository;
import com.lucasdias.nibble.auth.domain.RefreshTokenRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class ExpiredTokenCleaner {
    private final LoginTokenRepository loginTokenRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void deleteExpiredTokens() {
        Instant now = Instant.now();

        loginTokenRepository.deleteByExpiresAtBefore(now);
        refreshTokenRepository.deleteByExpiresAtBefore(now);
    }
}
