package com.lucasdias.nibble.repositories;

import com.lucasdias.nibble.entities.QuestionEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<QuestionEntity, Long> {
    Optional<QuestionEntity> findByIdAndTopicUserId(Long id, Long userId);
}
