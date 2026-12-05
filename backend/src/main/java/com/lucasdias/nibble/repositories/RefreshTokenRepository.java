package com.lucasdias.nibble.repositories;

import com.lucasdias.nibble.entities.RefreshTokenEntity;
import com.lucasdias.nibble.entities.UserEntity;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    List<RefreshTokenEntity> findAllByUserAndRevokedAtIsNull(UserEntity user);

    void deleteByExpiresAtBefore(Instant now);
}
