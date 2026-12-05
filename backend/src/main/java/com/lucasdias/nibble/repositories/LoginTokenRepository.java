package com.lucasdias.nibble.repositories;

import com.lucasdias.nibble.entities.LoginTokenEntity;
import com.lucasdias.nibble.entities.UserEntity;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface LoginTokenRepository extends JpaRepository<LoginTokenEntity, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<LoginTokenEntity> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<LoginTokenEntity> findFirstByUserOrderByIdDesc(UserEntity user);

    long countByUserAndExpiresAtAfter(UserEntity user, Instant now);

    void deleteByExpiresAtBefore(Instant now);
}
