package com.lucasdias.nibble.topic.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.lucasdias.nibble.topic.domain.*;
import com.lucasdias.nibble.user.domain.User;
import com.lucasdias.nibble.user.domain.UserNotFoundException;
import com.lucasdias.nibble.user.domain.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class TopicServiceTest {
    private static final String EMAIL = "lucas@email.com";
    private static final String TITLE = "Kotlin";
    private static final String LANGUAGE = "en";
    private static final String API_KEY = "sk-test";
    private static final String CORRECT_ANSWER = "val";

    @Mock
    private TopicRepository topicRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private LlmClient llmClient;

    @InjectMocks
    private TopicService topicService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(EMAIL);
    }

    @Test
    void findOrGenerateTopic_returnsSavedTopicWithoutCallingLlm() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        Topic savedTopic = new Topic(user, TITLE, LANGUAGE);

        when(topicRepository.findByUserAndTitleIgnoreCaseAndLanguage(user, TITLE, LANGUAGE))
                .thenReturn(Optional.of(savedTopic));

        Topic result = topicService.findOrGenerateTopic(1L, TITLE, LANGUAGE, API_KEY);

        assertSame(savedTopic, result);
        verify(llmClient, never()).generate(anyString(), anyString(), anyString());
    }

    @Test
    void findOrGenerateTopic_generatesAndSavesWhenTopicDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(topicRepository.findByUserAndTitleIgnoreCaseAndLanguage(user, TITLE, LANGUAGE))
                .thenReturn(Optional.empty());

        GeneratedTopic generatedTopic = new GeneratedTopic(
                List.of(new GeneratedCard("What is val?", "A read-only variable.")),
                List.of(new GeneratedQuestion(
                        "Which keyword declares a read-only variable?",
                        List.of(CORRECT_ANSWER, "var", "let", "const"),
                        0,
                        "val cannot be reassigned.")));

        when(llmClient.generate(TITLE, LANGUAGE, API_KEY)).thenReturn(generatedTopic);
        when(topicRepository.save(any(Topic.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Topic result = topicService.findOrGenerateTopic(1L, TITLE, LANGUAGE, API_KEY);

        assertEquals(1, result.getCards().size());
        assertEquals(1, result.getQuestions().size());

        Question question = result.getQuestions().get(0);
        assertEquals(CORRECT_ANSWER, question.getOptions().get(question.getCorrectOption()));
    }

    @Test
    void findOrGenerateTopic_returnsExistingTopicWhenSaveIsRejected() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        Topic existingTopic = new Topic(user, TITLE, LANGUAGE);
        when(topicRepository.findByUserAndTitleIgnoreCaseAndLanguage(user, TITLE, LANGUAGE))
                .thenReturn(Optional.empty(), Optional.of(existingTopic));

        GeneratedTopic generatedTopic = new GeneratedTopic(
                List.of(new GeneratedCard("What is val?", "A read-only variable.")),
                List.of(new GeneratedQuestion(
                        "Which keyword declares a read-only variable?",
                        List.of(CORRECT_ANSWER, "var", "let", "const"),
                        0,
                        "val cannot be reassigned.")));

        when(llmClient.generate(TITLE, LANGUAGE, API_KEY)).thenReturn(generatedTopic);
        when(topicRepository.save(any(Topic.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        Topic result = topicService.findOrGenerateTopic(1L, TITLE, LANGUAGE, API_KEY);

        assertSame(existingTopic, result);
    }

    @Test
    void findOrGenerateTopic_throwsWhenUserDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> topicService.findOrGenerateTopic(1L, TITLE, LANGUAGE, API_KEY));

        verify(llmClient, never()).generate(anyString(), anyString(), anyString());
    }
}
