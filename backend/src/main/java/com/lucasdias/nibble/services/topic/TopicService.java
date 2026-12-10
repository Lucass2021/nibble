package com.lucasdias.nibble.services.topic;

import com.lucasdias.nibble.dtos.llm.*;
import com.lucasdias.nibble.dtos.response.AnswerResponseDTO;
import com.lucasdias.nibble.entities.PostEntity;
import com.lucasdias.nibble.entities.TopicEntity;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.exceptions.PostNotFoundException;
import com.lucasdias.nibble.exceptions.UserNotFoundException;
import com.lucasdias.nibble.repositories.PostRepository;
import com.lucasdias.nibble.repositories.TopicRepository;
import com.lucasdias.nibble.repositories.UserRepository;
import com.lucasdias.nibble.services.llm.LlmService;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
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
    private final PostRepository postRepository;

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
            topic.addPost(
                    PostEntity.Type.CONCEPT, Map.of("title", card.title(), "content", card.content()), null, null);
        }

        for (GeneratedQuestionDTO question : generatedTopic.questions()) {
            String correctAnswer = question.options().get(question.correctOption());
            List<String> shuffledOptions = new ArrayList<>(question.options());
            Collections.shuffle(shuffledOptions);

            int correctIndex = shuffledOptions.indexOf(correctAnswer);

            topic.addPost(
                    PostEntity.Type.MULTIPLE_CHOICE,
                    Map.of("statement", question.statement(), "options", shuffledOptions),
                    Map.of("option", correctIndex),
                    question.explanation());
        }

        for (GeneratedTrueFalseDTO trueFalse : generatedTopic.trueFalse()) {
            int correctOption = trueFalse.answer() ? 0 : 1;

            topic.addPost(
                    PostEntity.Type.TRUE_FALSE,
                    Map.of("statement", trueFalse.statement()),
                    Map.of("option", correctOption),
                    trueFalse.explanation());
        }

        for (GeneratedFlashcardDTO flashcard : generatedTopic.flashcards()) {
            topic.addPost(
                    PostEntity.Type.FLASHCARD,
                    Map.of("front", flashcard.front(), "back", flashcard.back()),
                    null,
                    null);
        }

        try {
            return topicRepository.save(topic);
        } catch (DataIntegrityViolationException error) {
            return topicReaderService.findWithContent(user, title, language).orElseThrow(() -> error);
        }
    }

    public AnswerResponseDTO checkAnswer(Long userId, Long postId, int option) {
        PostEntity post =
                postRepository.findByIdAndTopicUserId(postId, userId).orElseThrow(() -> new PostNotFoundException());

        if (post.getType() != PostEntity.Type.MULTIPLE_CHOICE && post.getType() != PostEntity.Type.TRUE_FALSE) {
            throw new PostNotFoundException();
        }

        int correctOption = (Integer) post.getAnswer().get("option");
        boolean correct = correctOption == option;

        return new AnswerResponseDTO(correct, correctOption, post.getExplanation());
    }
}
