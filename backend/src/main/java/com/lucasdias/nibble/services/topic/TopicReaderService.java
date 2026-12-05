package com.lucasdias.nibble.services.topic;

import com.lucasdias.nibble.entities.TopicEntity;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.repositories.TopicRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class TopicReaderService {
    private final TopicRepository topicRepository;

    @Transactional(readOnly = true)
    public Optional<TopicEntity> findWithContent(UserEntity user, String title, String language) {
        Optional<TopicEntity> topic = topicRepository.findByUserAndTitleIgnoreCaseAndLanguage(user, title, language);

        topic.ifPresent(found -> {
            Hibernate.initialize(found.getCards());
            Hibernate.initialize(found.getQuestions());
        });

        return topic;
    }
}
