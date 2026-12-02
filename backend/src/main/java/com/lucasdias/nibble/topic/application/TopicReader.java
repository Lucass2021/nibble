package com.lucasdias.nibble.topic.application;

import com.lucasdias.nibble.topic.domain.Topic;
import com.lucasdias.nibble.topic.domain.TopicRepository;
import com.lucasdias.nibble.user.domain.User;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class TopicReader {
    private final TopicRepository topicRepository;

    @Transactional(readOnly = true)
    public Optional<Topic> findWithContent(User user, String title, String language) {
        Optional<Topic> topic = topicRepository.findByUserAndTitleIgnoreCaseAndLanguage(user, title, language);

        topic.ifPresent(found -> {
            Hibernate.initialize(found.getCards());
            Hibernate.initialize(found.getQuestions());
        });

        return topic;
    }
}
