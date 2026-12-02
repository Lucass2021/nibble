package com.lucasdias.nibble.topic.application;

import com.lucasdias.nibble.topic.domain.*;
import com.lucasdias.nibble.user.domain.User;
import com.lucasdias.nibble.user.domain.UserNotFoundException;
import com.lucasdias.nibble.user.domain.UserRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TopicService {
    private final TopicRepository topicRepository;
    private final UserRepository userRepository;
    private final LlmClient llmClient;

    public Topic findOrGenerateTopic(Long userId, String title, String language, String apiKey) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException());

        return topicRepository
                .findByUserAndTitleIgnoreCaseAndLanguage(user, title, language)
                .orElseGet(() -> generateAndSaveTopic(user, title, language, apiKey));
    }

    private Topic generateAndSaveTopic(User user, String title, String language, String apiKey) {
        GeneratedTopic generatedTopic = llmClient.generate(title, language, apiKey);
        Topic topic = new Topic(user, title, language);

        for (GeneratedCard card : generatedTopic.cards()) {
            topic.addCard(card.title(), card.content());
        }

        for (GeneratedQuestion question : generatedTopic.questions()) {
            String correctAnswer = question.options().get(question.correctOption());
            List<String> shuffledOptions = new ArrayList<>(question.options());
            Collections.shuffle(shuffledOptions);

            int correctIndex = shuffledOptions.indexOf(correctAnswer);

            topic.addQuestion(question.statement(), shuffledOptions, correctIndex, question.explanation());
        }

        try {
            return topicRepository.save(topic);
        } catch (DataIntegrityViolationException error) {
            return topicRepository
                    .findByUserAndTitleIgnoreCaseAndLanguage(user, title, language)
                    .orElseThrow(() -> error);
        }
    }
}
