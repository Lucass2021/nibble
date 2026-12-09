package com.lucasdias.nibble.repositories;

import com.lucasdias.nibble.entities.PostEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<PostEntity, Long> {
    Optional<PostEntity> findByIdAndTopicUserId(Long id, Long userId);
}
