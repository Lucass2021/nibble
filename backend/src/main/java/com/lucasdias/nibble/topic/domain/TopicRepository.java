package com.lucasdias.nibble.topic.domain;

import com.lucasdias.nibble.user.domain.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TopicRepository extends JpaRepository<Topic, Long> {
    Optional<Topic> findByUserAndTitleIgnoreCaseAndLanguage(User user, String title, String language);
}
