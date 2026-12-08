package com.lucasdias.nibble.services.topic;

import com.lucasdias.nibble.dtos.llm.GeneratedCardDTO;
import com.lucasdias.nibble.dtos.llm.GeneratedQuestionDTO;
import com.lucasdias.nibble.dtos.llm.GeneratedTopicDTO;
import com.lucasdias.nibble.dtos.response.AnswerResponseDTO;
import com.lucasdias.nibble.entities.QuestionEntity;
import com.lucasdias.nibble.entities.TopicEntity;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.exceptions.QuestionNotFoundException;
import com.lucasdias.nibble.exceptions.UserNotFoundException;
import com.lucasdias.nibble.repositories.QuestionRepository;
import com.lucasdias.nibble.repositories.TopicRepository;
import com.lucasdias.nibble.repositories.UserRepository;
import com.lucasdias.nibble.services.llm.LlmService;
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
    private final LlmService llmService;
    private final TopicReaderService topicReaderService;
    private final QuestionRepository questionRepository;

    public TopicEntity findOrGenerateTopic(Long userId, String title, String language, String apiKey) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException());

        return topicReaderService
                .findWithContent(user, title, language)
                .orElseGet(() -> generateAndSaveTopic(user, title, language, apiKey));
    }

    private TopicEntity generateAndSaveTopic(UserEntity user, String title, String language, String apiKey) {
        GeneratedTopicDTO generatedTopic = llmService.generate(title, language, apiKey);
        TopicEntity topic = new TopicEntity(user, title, language);

        for (GeneratedCardDTO card : generatedTopic.cards()) {
            topic.addCard(card.title(), card.content());
        }

        for (GeneratedQuestionDTO question : generatedTopic.questions()) {
            String correctAnswer = question.options().get(question.correctOption());
            List<String> shuffledOptions = new ArrayList<>(question.options());
            Collections.shuffle(shuffledOptions);

            int correctIndex = shuffledOptions.indexOf(correctAnswer);

            topic.addQuestion(question.statement(), shuffledOptions, correctIndex, question.explanation());
        }

        try {
            return topicRepository.save(topic);
        } catch (DataIntegrityViolationException error) {
            return topicReaderService.findWithContent(user, title, language).orElseThrow(() -> error);
        }
    }

    public AnswerResponseDTO checkAnswer(Long userId, Long questionId, int option) {
        QuestionEntity question = questionRepository
                .findByIdAndTopicUserId(questionId, userId)
                .orElseThrow(() -> new QuestionNotFoundException());

        boolean correct = question.getCorrectOption() == option;

        return new AnswerResponseDTO(correct, question.getCorrectOption(), question.getExplanation());
    }
}
