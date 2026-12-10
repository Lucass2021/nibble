package com.lucasdias.nibble.services.topic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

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
import java.util.List;
import java.util.Map;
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
    private LlmService llmService;

    @Mock
    private TopicReaderService topicReaderService;

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private TopicService topicService;

    private UserEntity user;

    @BeforeEach
    void setUp() {
        user = new UserEntity(EMAIL);
    }

    @Test
    void findOrGenerateTopic_returnsSavedTopicWithoutCallingLlm() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        TopicEntity savedTopic = new TopicEntity(user, TITLE, LANGUAGE);

        when(topicReaderService.findWithContent(user, TITLE, LANGUAGE)).thenReturn(Optional.of(savedTopic));

        TopicEntity result = topicService.findOrGenerateTopic(1L, TITLE, LANGUAGE, API_KEY);

        assertSame(savedTopic, result);
        verify(llmService, never()).generate(anyString(), anyString(), anyString());
    }

    @Test
    void findOrGenerateTopic_generatesAndSavesWhenTopicDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(topicReaderService.findWithContent(user, TITLE, LANGUAGE)).thenReturn(Optional.empty());

        GeneratedTopicDTO generatedTopic = new GeneratedTopicDTO(
                List.of(new GeneratedCardDTO("What is val?", "A read-only variable.")),
                List.of(new GeneratedQuestionDTO(
                        "Which keyword declares a read-only variable?",
                        List.of(CORRECT_ANSWER, "var", "let", "const"),
                        0,
                        "val cannot be reassigned.")),
                List.of(new GeneratedTrueFalseDTO("val can be reassigned.", false, "val is read-only.")),
                List.of(new GeneratedFlashcardDTO("val", "A variable that cannot be reassigned.")));

        when(llmService.generate(TITLE, LANGUAGE, API_KEY)).thenReturn(generatedTopic);
        when(topicRepository.save(any(TopicEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TopicEntity result = topicService.findOrGenerateTopic(1L, TITLE, LANGUAGE, API_KEY);

        assertEquals(4, result.getPosts().size());
        assertEquals(PostEntity.Type.CONCEPT, result.getPosts().get(0).getType());

        PostEntity question = result.getPosts().get(1);
        assertEquals(PostEntity.Type.MULTIPLE_CHOICE, question.getType());
        assertEquals(1, question.getPosition());

        List<String> options = (List<String>) question.getContent().get("options");
        int correctOption = (Integer) question.getAnswer().get("option");
        assertEquals(CORRECT_ANSWER, options.get(correctOption));

        PostEntity trueFalse = result.getPosts().get(2);
        assertEquals(PostEntity.Type.TRUE_FALSE, trueFalse.getType());
        assertEquals(1, trueFalse.getAnswer().get("option"));

        PostEntity flashcard = result.getPosts().get(3);
        assertEquals(PostEntity.Type.FLASHCARD, flashcard.getType());
        assertEquals("val", flashcard.getContent().get("front"));
        assertNull(flashcard.getAnswer());
    }

    @Test
    void findOrGenerateTopic_returnsExistingTopicWhenSaveIsRejected() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        TopicEntity existingTopic = new TopicEntity(user, TITLE, LANGUAGE);
        when(topicReaderService.findWithContent(user, TITLE, LANGUAGE))
                .thenReturn(Optional.empty(), Optional.of(existingTopic));

        GeneratedTopicDTO generatedTopic = new GeneratedTopicDTO(
                List.of(new GeneratedCardDTO("What is val?", "A read-only variable.")),
                List.of(new GeneratedQuestionDTO(
                        "Which keyword declares a read-only variable?",
                        List.of(CORRECT_ANSWER, "var", "let", "const"),
                        0,
                        "val cannot be reassigned.")),
                List.of(),
                List.of());

        when(llmService.generate(TITLE, LANGUAGE, API_KEY)).thenReturn(generatedTopic);
        when(topicRepository.save(any(TopicEntity.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        TopicEntity result = topicService.findOrGenerateTopic(1L, TITLE, LANGUAGE, API_KEY);

        assertSame(existingTopic, result);
    }

    @Test
    void findOrGenerateTopic_throwsWhenUserDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> topicService.findOrGenerateTopic(1L, TITLE, LANGUAGE, API_KEY));

        verify(llmService, never()).generate(anyString(), anyString(), anyString());
    }

    @Test
    void checkAnswer_returnsCorrectWhenOptionMatches() {
        when(postRepository.findByIdAndTopicUserId(7L, 1L))
                .thenReturn(Optional.of(post(PostEntity.Type.MULTIPLE_CHOICE)));

        AnswerResponseDTO result = topicService.checkAnswer(1L, 7L, 0);

        assertTrue(result.correct());
    }

    @Test
    void checkAnswer_returnsWrongWithRightOptionAndExplanation() {
        when(postRepository.findByIdAndTopicUserId(7L, 1L))
                .thenReturn(Optional.of(post(PostEntity.Type.MULTIPLE_CHOICE)));

        AnswerResponseDTO result = topicService.checkAnswer(1L, 7L, 2);

        assertFalse(result.correct());
        assertEquals(0, result.correctOption());
        assertEquals("val cannot be reassigned.", result.explanation());
    }

    @Test
    void checkAnswer_throwsWhenPostIsNotFromUser() {
        when(postRepository.findByIdAndTopicUserId(7L, 1L)).thenReturn(Optional.empty());

        assertThrows(PostNotFoundException.class, () -> topicService.checkAnswer(1L, 7L, 0));
    }

    @Test
    void checkAnswer_throwsWhenPostIsNotAQuestion() {
        when(postRepository.findByIdAndTopicUserId(7L, 1L)).thenReturn(Optional.of(post(PostEntity.Type.CONCEPT)));

        assertThrows(PostNotFoundException.class, () -> topicService.checkAnswer(1L, 7L, 0));
    }

    @Test
    void checkAnswer_acceptsTrueFalse() {
        when(postRepository.findByIdAndTopicUserId(7L, 1L)).thenReturn(Optional.of(post(PostEntity.Type.TRUE_FALSE)));

        AnswerResponseDTO result = topicService.checkAnswer(1L, 7L, 0);

        assertTrue(result.correct());
    }

    @Test
    void checkAnswer_throwsWhenPostIsFlashcard() {
        when(postRepository.findByIdAndTopicUserId(7L, 1L)).thenReturn(Optional.of(post(PostEntity.Type.FLASHCARD)));

        assertThrows(PostNotFoundException.class, () -> topicService.checkAnswer(1L, 7L, 0));
    }

    private PostEntity post(PostEntity.Type type) {
        return new PostEntity(
                new TopicEntity(user, TITLE, LANGUAGE),
                0,
                type,
                Map.of(
                        "statement",
                        "Which keyword declares a read-only variable?",
                        "options",
                        List.of(CORRECT_ANSWER, "var", "let", "const")),
                Map.of("option", 0),
                "val cannot be reassigned.");
    }
}
