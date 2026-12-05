package com.lucasdias.nibble.services.topic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.lucasdias.nibble.TestcontainersConfiguration;
import com.lucasdias.nibble.dtos.llm.GeneratedCardDTO;
import com.lucasdias.nibble.dtos.llm.GeneratedQuestionDTO;
import com.lucasdias.nibble.dtos.llm.GeneratedTopicDTO;
import com.lucasdias.nibble.entities.TopicEntity;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.repositories.UserRepository;
import com.lucasdias.nibble.services.llm.LlmService;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "jwt.secret=dGVzdC1vbmx5LWp3dC1zZWNyZXQtbm90LWZvci1wcm9kdWN0aW9u")
class TopicServiceConcurrencyTest {
    private static final String EMAIL = "concurrency@email.com";
    private static final String TITLE = "Kotlin";
    private static final String LANGUAGE = "en";
    private static final String API_KEY = "sk-test";

    @Autowired
    private TopicService topicService;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private LlmService llmService;

    @Test
    void findOrGenerateTopic_sameTopicTwiceAtOnce_savesOnlyOne() throws Exception {
        UserEntity user = userRepository.save(new UserEntity(EMAIL));

        GeneratedTopicDTO generatedTopic = new GeneratedTopicDTO(
                List.of(new GeneratedCardDTO("What is val?", "A read-only variable.")),
                List.of(new GeneratedQuestionDTO(
                        "Which keyword declares a read-only variable?",
                        List.of("val", "var", "let", "const"),
                        0,
                        "val cannot be reassigned.")));

        CountDownLatch bothInsideLlm = new CountDownLatch(2);

        when(llmService.generate(TITLE, LANGUAGE, API_KEY)).thenAnswer(invocation -> {
            bothInsideLlm.countDown();
            bothInsideLlm.await(5, TimeUnit.SECONDS);
            return generatedTopic;
        });

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<TopicEntity> first =
                    executor.submit(() -> topicService.findOrGenerateTopic(user.getId(), TITLE, LANGUAGE, API_KEY));
            Future<TopicEntity> second =
                    executor.submit(() -> topicService.findOrGenerateTopic(user.getId(), TITLE, LANGUAGE, API_KEY));

            assertEquals(first.get().getId(), second.get().getId());
        }
    }
}
