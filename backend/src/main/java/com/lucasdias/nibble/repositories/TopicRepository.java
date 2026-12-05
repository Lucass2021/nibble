package com.lucasdias.nibble.repositories;

import com.lucasdias.nibble.entities.TopicEntity;
import com.lucasdias.nibble.entities.UserEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepository extends JpaRepository<TopicEntity, Long> {
    Optional<TopicEntity> findByUserAndTitleIgnoreCaseAndLanguage(UserEntity user, String title, String language);
}
